package io.github.campfirevigil.mixin;

import io.github.campfirevigil.RestInteraction;
import io.github.campfirevigil.Rester;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public class RestAtCampfire {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void startRestingOnUse(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hit,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!((Object) this instanceof CampfireBlock)) {
            return;
        }

        if (!RestInteraction.canStartResting(player.getMainHandItem())) {
            return;
        }

        if (level.isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }

        final var rester = (Rester) player;
        if (rester.isResting() && rester.getRestingPos().orElseThrow().equals(pos)) {
            rester.stopResting(true);
        } else {
            rester.startResting(level, state, pos).ifPresent(problem -> player.displayClientMessage(problem.message, true));
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
