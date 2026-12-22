package io.github.campfirevigil.mixin;

import java.util.Optional;

import io.github.campfirevigil.RestHandler;
import io.github.campfirevigil.RestingProblem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class SpecializeRestingForServerPlayer extends AddRestingToPlayer {
    protected SpecializeRestingForServerPlayer(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    private ServerPlayer asServerPlayer() {
        return (ServerPlayer) (Object) this;
    }

    @Override
    public Optional<RestingProblem> startResting(Level level, BlockState state, BlockPos pos) {
        if (this.isResting()) {
            return Optional.of(RestingProblem.ALREADY_RESTING);
        }
        if (!level.dimensionType().bedWorks() || !level.dimensionType().natural()) {
            return Optional.of(RestingProblem.NOT_ALLOWED_IN_DIMENSION);
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
            || !((ServerLevel) level).canSleepThroughNights()) {
            return Optional.of(RestingProblem.IMPOSSIBLE);
        }
        if (!state.getValue(CampfireBlock.LIT)) {
            return Optional.of(RestingProblem.UNLIT);
        }
        if (level.isDay()) {
            return Optional.of(RestingProblem.NOT_POSSIBLE_NOW);
        }

        final var result = super.startResting(level, state, pos);
        this.asServerPlayer().resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        ((RestHandler) level).updateRestingPlayerList();
        return result;
    }

    @Override
    public void stopResting(boolean updateResters) {
        final var level = (ServerLevel) this.level();
        final var handler = (RestHandler) level;
        level.getChunkSource().broadcastAndSend(this, new ClientboundAnimatePacket(this, 2));
        super.stopResting(updateResters);
        if (updateResters) {
            handler.updateRestingPlayerList();
        }
    }

    @Inject(at = @At("TAIL"), method = "disconnect")
    private void stopRestingOnDisconnect(CallbackInfo info) {
        if (this.isResting()) {
            this.stopResting(false);
        }
    }
}
