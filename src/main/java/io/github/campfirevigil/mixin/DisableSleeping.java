package io.github.campfirevigil.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Either;

import io.github.campfirevigil.CampfireVigilMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

@Mixin(BedBlock.class)
public class DisableSleeping {
    @WrapOperation(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;startSleepInBed(Lnet/minecraft/core/BlockPos;)Lcom/mojang/datafixers/util/Either;"
        ),
        method = "useWithoutItem"
    )
    private Either<BedSleepingProblem, Unit> respectBedConfig(
        Player player,
        BlockPos pos,
        Operation<Either<BedSleepingProblem, Unit>> original
    ) {
        if (CampfireVigilMod.config.allowBedSleeping) {
            return original.call(player, pos);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return Either.right(Unit.INSTANCE);
        }

        final Direction direction = serverPlayer.level().getBlockState(pos).getValue(HorizontalDirectionalBlock.FACING);
        if (serverPlayer.isSleeping() || !serverPlayer.isAlive()) {
            return Either.left(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
        if (!serverPlayer.level().dimensionType().natural()) {
            return Either.left(Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
        }

        final var accessor = (ServerPlayerBedAccessor) serverPlayer;
        if (!accessor.invokeBedInRange(pos, direction)) {
            return Either.left(Player.BedSleepingProblem.TOO_FAR_AWAY);
        }
        if (accessor.invokeBedBlocked(pos, direction)) {
            return Either.left(Player.BedSleepingProblem.OBSTRUCTED);
        }

        serverPlayer.setRespawnPosition(serverPlayer.level().dimension(), pos, serverPlayer.getYRot(), false, true);
        return Either.right(Unit.INSTANCE);
    }
}
