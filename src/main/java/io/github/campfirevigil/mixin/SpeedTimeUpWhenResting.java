package io.github.campfirevigil.mixin;

import java.util.ArrayList;
import java.util.Set;
import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.campfirevigil.CampfireVigilMod;
import io.github.campfirevigil.RestCompletionState;
import io.github.campfirevigil.RestEligibility;
import io.github.campfirevigil.RestHandler;
import io.github.campfirevigil.RestNightClock;
import io.github.campfirevigil.RestStatus;
import io.github.campfirevigil.Rester;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.gameevent.GameEvent;

@Mixin(ServerLevel.class)
public class SpeedTimeUpWhenResting implements RestHandler {
    private static final long DAY_LENGTH = 24000L;
    private static final Component RESTING = Component.translatable("campfirevigil.rest.resting");
    private static final Component CANCEL_RESTING = Component.translatable("campfirevigil.rest.cancel");
    private static final String PLAYERS_RESTING = "campfirevigil.rest.players_resting";

    private final RestStatus restStatus = new RestStatus();
    private final RestCompletionState completionState = new RestCompletionState();
    private final RestNightClock nightClock = new RestNightClock(DAY_LENGTH, CampfireVigilMod.config.restTimeSpeed);
    private boolean completingMorning;

    private ServerLevel level() {
        return (ServerLevel) (Object) this;
    }

    @Override
    public RestStatus getRestStatus() {
        return this.restStatus;
    }

    private void announceRestStatus() {
        final var level = this.level();
        final int percentage = level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
        final boolean bedRestMode = !CampfireVigilMod.config.allowBedSleeping;
        final boolean hasCustomRest = this.restStatus.campfireResters() > 0
            || (bedRestMode && this.restStatus.bedSleepers() > 0);

        final Component message;
        if (hasCustomRest && this.restStatus.areEnoughResting(percentage)) {
            message = RESTING;
        } else if (!hasCustomRest) {
            message = CANCEL_RESTING;
        } else {
            message = Component.translatable(
                PLAYERS_RESTING,
                this.restStatus.amountResting(),
                this.restStatus.restersNeeded(percentage)
            );
        }

        for (final var player : level.players()) {
            player.displayClientMessage(message, true);
        }
    }

    @Override
    public void updateRestingPlayerList() {
        final var level = this.level();
        final var participants = new ArrayList<RestStatus.Participant>();

        for (final var player : level.players()) {
            if (player.isSpectator()) {
                participants.add(RestStatus.Participant.activeSpectator());
                continue;
            }
            if (player.isSleeping()) {
                participants.add(RestStatus.Participant.activeBedSleeper());
                continue;
            }
            final var rester = (Rester) player;
            if (rester.isResting()) {
                participants.add(RestStatus.Participant.activeCampfireRester(rester.getRestingPos().orElseThrow()));
            } else {
                participants.add(RestStatus.Participant.activeAwake());
            }
        }

        final boolean bedRestMode = !CampfireVigilMod.config.allowBedSleeping;
        final boolean shouldAnnounce = this.restStatus.update(participants, bedRestMode);
        this.completionState.syncActive(this.restStatus.activeCampfirePositions());
        if (shouldAnnounce && !this.completingMorning) {
            this.announceRestStatus();
        }
    }

    private void rouseRestingPlayers() {
        for (final var player : this.level().players()) {
            final var rester = (Rester) player;
            if (rester.isResting()) {
                rester.stopResting(false);
            }
        }
        this.restStatus.removeAllResters();
        this.completionState.syncActive(Set.of());
    }

    private void setAndBroadcastDayTime(long time) {
        final var level = this.level();
        level.setDayTime(time);
        level.getServer().getPlayerList().broadcastAll(
            new ClientboundSetTimePacket(
                level.getGameTime(),
                time,
                level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
            ),
            level.dimension()
        );
    }

    private void extinguishCampfire(BlockPos pos) {
        final var level = this.level();
        final var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CampfireBlock) || !state.getValue(CampfireBlock.LIT)) {
            return;
        }

        level.levelEvent(null, 1009, pos, 0);
        CampfireBlock.dowse(null, level, pos, state);
        level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), 11);
        level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);

        final var payload = new CampfireVigilMod.DowseCampfirePayload(pos);
        for (final var player : PlayerLookup.tracking(level, pos)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @ModifyExpressionValue(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"
        ),
        method = "tickTime"
    )
    private boolean shouldDoNormalTimeAdvance(boolean original) {
        return this.nightClock.isAccelerating() ? false : original;
    }

    @ModifyExpressionValue(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/players/SleepStatus;areEnoughSleeping(I)Z"
        ),
        method = "tick"
    )
    private boolean shouldUseVanillaBedNightSkip(boolean original) {
        return CampfireVigilMod.config.allowBedSleeping ? original : false;
    }

    @Shadow
    private void resetWeatherCycle() {
        throw new AssertionError();
    }

    @Shadow
    private void wakeUpAllPlayers() {
        throw new AssertionError();
    }

    @Inject(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;advanceWeatherCycle()V",
            shift = At.Shift.AFTER
        ),
        method = "tick"
    )
    private void speedTimeUp(BooleanSupplier shouldKeepTicking, CallbackInfo info) {
        final var level = this.level();
        final long currentTime = level.getLevelData().getDayTime();
        final int percentage = level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
        final boolean bedRestMode = !CampfireVigilMod.config.allowBedSleeping;
        final boolean enoughCombinedRest = RestEligibility.canAccelerate(
            this.restStatus,
            bedRestMode,
            percentage
        );

        this.nightClock.setStep(CampfireVigilMod.config.restTimeSpeed);
        final var result = this.nightClock.tick(currentTime, enoughCombinedRest);
        if (!enoughCombinedRest && level.isDay()) {
            this.completionState.cancelNight();
        }
        if (!enoughCombinedRest && level.isDay() && !CampfireVigilMod.config.allowBedSleeping
            && this.restStatus.bedSleepers() > 0) {
            this.completingMorning = true;
            try {
                this.wakeUpAllPlayers();
            } finally {
                this.completingMorning = false;
            }
        }
        if (result.newTime() != null) {
            this.setAndBroadcastDayTime(result.newTime());
        }
        if (!result.finished()) {
            return;
        }

        final boolean skippedByCampfire = this.completionState.finishMorning();
        final Set<BlockPos> toExtinguish = this.completionState.consumePendingExtinguish();

        this.completingMorning = true;
        try {
            this.wakeUpAllPlayers();
            this.rouseRestingPlayers();
        } finally {
            this.completingMorning = false;
        }

        if (skippedByCampfire) {
            for (final var pos : toExtinguish) {
                this.extinguishCampfire(pos);
            }
        }
        if (level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
            this.resetWeatherCycle();
        }
    }
}

