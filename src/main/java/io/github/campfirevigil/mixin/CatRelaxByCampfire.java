package io.github.campfirevigil.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.campfirevigil.Rester;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;

@Mixin(targets = {"net.minecraft.world.entity.animal.Cat$CatRelaxOnOwnerGoal"})
public class CatRelaxByCampfire {
    @org.spongepowered.asm.mixin.Shadow
    private Player ownerPlayer;

    @org.spongepowered.asm.mixin.Shadow
    private BlockPos goalPos;

    @WrapOperation(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z"),
        method = "canUse"
    )
    private boolean isSleepingOrRestingCanUse(LivingEntity entity, Operation<Boolean> original) {
        return original.call(entity) || ((Rester) entity).isResting();
    }

    @WrapOperation(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSleeping()Z"),
        method = "canContinueToUse"
    )
    private boolean isSleepingOrRestingCanContinueToUse(Player player, Operation<Boolean> original) {
        return original.call(player) || ((Rester) player).isResting();
    }

    @org.spongepowered.asm.mixin.Shadow
    private boolean spaceIsOccupied() {
        throw new AssertionError();
    }

    @Inject(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;blockPosition()Lnet/minecraft/core/BlockPos;"),
        method = "canUse",
        cancellable = true
    )
    private void relaxByFire(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> info) {
        if (this.ownerPlayer.isSleeping()) {
            return;
        }
        final var rester = (Rester) this.ownerPlayer;
        this.goalPos = rester.getRestingPos().orElseThrow();
        info.setReturnValue(!this.spaceIsOccupied());
    }

    @WrapOperation(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getSleepTimer()I"),
        method = "stop"
    )
    private int hasAlwaysRestedLongEnough(Player player, Operation<Integer> original) {
        if (player.isSleeping()) {
            return original.call(player);
        }
        return 100;
    }

    @com.llamalad7.mixinextras.injector.WrapWithCondition(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Cat;randomTeleport(DDDZ)Z"),
        method = "giveMorningGift"
    )
    private boolean disableTeleportWhenResting(Cat cat, double x, double y, double z, boolean broadcastEvent) {
        return this.ownerPlayer.isSleeping();
    }
}
