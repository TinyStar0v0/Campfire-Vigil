package io.github.campfirevigil.mixin;

import io.github.campfirevigil.RestHandler;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class UpdateRestersOnSleepingListChange {
    @Inject(method = "updateSleepingPlayerList", at = @At("TAIL"))
    private void updateResters(CallbackInfo info) {
        ((RestHandler) (Object) this).updateRestingPlayerList();
    }
}
