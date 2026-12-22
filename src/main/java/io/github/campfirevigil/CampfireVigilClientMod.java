package io.github.campfirevigil;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.level.block.CampfireBlock;

public class CampfireVigilClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CampfireVigilMod.DOWSE_CAMPFIRE, (payload, context) -> {
            final var pos = payload.pos();
            final var level = context.client().level;
            if (level != null) {
                final var state = level.getBlockState(pos);
                CampfireBlock.dowse(null, level, pos, state);
            }
        });
    }
}
