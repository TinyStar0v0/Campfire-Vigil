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

    public static ModConfig defaults() {
        return new ModConfig();
    }

    public static ModConfig fromJson(String json) {
        if (json == null || json.isBlank()) {
            return defaults();
        }

        try {
            final JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return defaults();
            }

            final JsonObject object = root.getAsJsonObject();
            final ModConfig config = defaults();
            if (object.has("allowBedSleeping")
                && object.get("allowBedSleeping").isJsonPrimitive()
                && object.getAsJsonPrimitive("allowBedSleeping").isBoolean()) {
                config.allowBedSleeping = object.get("allowBedSleeping").getAsBoolean();
            }
            return config;
        } catch (RuntimeException ignored) {
            return defaults();
        }
    }

    public static ModConfig loadOrCreate(Path file) {
        try {
            if (Files.exists(file)) {
                return fromJson(Files.readString(file, StandardCharsets.UTF_8));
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

    public String toJson() {
        return GSON.toJson(this);
    }
}
