package io.github.campfirevigil;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean allowBedSleeping = true;
    public boolean campfireUnlitByDefault = true;
    public long restTimeSpeed = 20L;
    public double campfireRestRadius = 7.5D;

    public static ModConfig defaults() {
        return new ModConfig();
    }

    private static ModConfig parse(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        try {
            final JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return null;
            }

            final JsonObject object = root.getAsJsonObject();
            final ModConfig config = defaults();

            if (object.has("allowBedSleeping")
                && object.get("allowBedSleeping").isJsonPrimitive()
                && object.getAsJsonPrimitive("allowBedSleeping").isBoolean()) {
                config.allowBedSleeping = object.get("allowBedSleeping").getAsBoolean();
            }
            if (object.has("campfireUnlitByDefault")
                && object.get("campfireUnlitByDefault").isJsonPrimitive()
                && object.getAsJsonPrimitive("campfireUnlitByDefault").isBoolean()) {
                config.campfireUnlitByDefault = object.get("campfireUnlitByDefault").getAsBoolean();
            }
            if (object.has("restTimeSpeed")
                && object.get("restTimeSpeed").isJsonPrimitive()
                && object.getAsJsonPrimitive("restTimeSpeed").isNumber()) {
                config.restTimeSpeed = Math.max(1L, object.get("restTimeSpeed").getAsLong());
            }
            if (object.has("campfireRestRadius")
                && object.get("campfireRestRadius").isJsonPrimitive()
                && object.getAsJsonPrimitive("campfireRestRadius").isNumber()) {
                config.campfireRestRadius = Math.max(0.5D, object.get("campfireRestRadius").getAsDouble());
            }

            return config;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static ModConfig fromJson(String json) {
        final ModConfig parsed = parse(json);
        return parsed == null ? defaults() : parsed;
    }

    public static ModConfig loadOrCreate(Path file) {
        try {
            if (Files.exists(file)) {
                final ModConfig parsed = parse(Files.readString(file, StandardCharsets.UTF_8));
                if (parsed == null) {
                    return defaults();
                }
                Files.writeString(file, parsed.toJson(), StandardCharsets.UTF_8);
                return parsed;
            }

            final ModConfig config = defaults();
            final Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, config.toJson(), StandardCharsets.UTF_8);
            return config;
        } catch (IOException | RuntimeException ignored) {
            return defaults();
        }
    }

    public static boolean save(Path file, ModConfig config) {
        try {
            final Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, config.toJson(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException | RuntimeException ignored) {
            return false;
        }
    }

    public String toJson() {
        return GSON.toJson(this);
    }
}
