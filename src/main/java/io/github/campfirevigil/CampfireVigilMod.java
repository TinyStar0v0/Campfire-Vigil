package io.github.campfirevigil;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public class CampfireVigilMod implements ModInitializer {
    public static final String MOD_ID = "campfirevigil";
    public static final CustomPacketPayload.Type<DowseCampfirePayload> DOWSE_CAMPFIRE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "dowse_campfire"));
    public static ModConfig config = ModConfig.defaults();

    @Override
    public void onInitialize() {
        config = ModConfig.loadOrCreate(
            FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json")
        );
        PayloadTypeRegistry.playS2C().register(DOWSE_CAMPFIRE, DowseCampfirePayload.STREAM_CODEC);
    }

    public record DowseCampfirePayload(BlockPos pos) implements CustomPacketPayload {
        public static final Type<DowseCampfirePayload> TYPE = DOWSE_CAMPFIRE;
        public static final StreamCodec<RegistryFriendlyByteBuf, DowseCampfirePayload> STREAM_CODEC =
            StreamCodec.composite(
                BlockPos.STREAM_CODEC, DowseCampfirePayload::pos,
                DowseCampfirePayload::new
            );

        @Override
        public Type<DowseCampfirePayload> type() {
            return TYPE;
        }
    }
}
