package io.github.campfirevigil;

import java.nio.file.Path;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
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

    public static Path configPath = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json");
    public static ModConfig config = ModConfig.loadOrCreate(configPath);

    @Override
    public void onInitialize() {
        reloadConfig();
        PayloadTypeRegistry.playS2C().register(DOWSE_CAMPFIRE, DowseCampfirePayload.STREAM_CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            CampfireVigilCommand.register(dispatcher)
        );
    }

    public static void reloadConfig() {
        config = ModConfig.loadOrCreate(configPath);
    }

    public static boolean saveConfig() {
        return ModConfig.save(configPath, config);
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
