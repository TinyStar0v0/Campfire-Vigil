package io.github.campfirevigil.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.campfirevigil.Rester;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;

@Mixin(ClientPacketListener.class)
public class HijackStopSleepPacket {
    @WrapOperation(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;stopSleepInBed(ZZ)V"
        ),
        method = "handleAnimate"
    )
    private void stopSleepOrRest(
        Player player,
        boolean resetSleepTimer,
        boolean updateSleepingList,
        Operation<Void> original
    ) {
        final var rester = (Rester) player;
        if (player.isSleeping()) {
            original.call(player, resetSleepTimer, updateSleepingList);
        } else if (rester.isResting()) {
            rester.stopResting(updateSleepingList);
        }
    }
}
