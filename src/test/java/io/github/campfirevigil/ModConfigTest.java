package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModConfigTest {
    @Test
    void bedsAreUsableByDefault() {
        assertTrue(ModConfig.defaults().allowBedSleeping);
    }

    @Test
    void campfiresAreUnlitByDefault() {
        assertTrue(ModConfig.defaults().campfireUnlitByDefault);
    }

    @Test
    void defaultRestSpeedIsFasterThanLegacyFive() {
        assertEquals(20L, ModConfig.defaults().restTimeSpeed);
    }

    @Test
    void campfireRestRadiusDefaultsToSevenPointFive() {
        assertEquals(7.5D, ModConfig.defaults().campfireRestRadius, 0.0001D);
    }

    @Test
    void bedsCanBeDisabledInJson() {
        final var config = ModConfig.fromJson("{\"allowBedSleeping\":false}");
        assertFalse(config.allowBedSleeping);
    }

    @Test
    void newOptionsCanBeParsed() {
        final var config = ModConfig.fromJson(
            "{\"campfireUnlitByDefault\":false,\"restTimeSpeed\":35,\"campfireRestRadius\":12.5}"
        );
        assertFalse(config.campfireUnlitByDefault);
        assertEquals(35L, config.restTimeSpeed);
        assertEquals(12.5D, config.campfireRestRadius, 0.0001D);
    }

    @Test
    void nonPositiveValuesAreClamped() {
        final var config = ModConfig.fromJson(
            "{\"restTimeSpeed\":0,\"campfireRestRadius\":-2}"
        );
        assertEquals(1L, config.restTimeSpeed);
        assertEquals(0.5D, config.campfireRestRadius, 0.0001D);
    }

    @Test
    void missingOrBrokenJsonFallsBackToDefaults() {
        final var missing = ModConfig.fromJson("{}");
        assertTrue(missing.allowBedSleeping);
        assertTrue(missing.campfireUnlitByDefault);
        assertEquals(20L, missing.restTimeSpeed);
        assertEquals(7.5D, missing.campfireRestRadius, 0.0001D);
        assertTrue(ModConfig.fromJson("not json").allowBedSleeping);
    }

    @Test
    void serializesAllOptions() {
        final var config = new ModConfig();
        config.allowBedSleeping = false;
        config.campfireUnlitByDefault = false;
        config.restTimeSpeed = 40L;
        config.campfireRestRadius = 12.5D;
        final String json = config.toJson();
        assertTrue(json.contains("\"allowBedSleeping\": false"));
        assertTrue(json.contains("\"campfireUnlitByDefault\": false"));
        assertTrue(json.contains("\"restTimeSpeed\": 40"));
        assertTrue(json.contains("\"campfireRestRadius\": 12.5"));
    }

    @Test
    void loadOrCreateWritesDefaults(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        final var loaded = ModConfig.loadOrCreate(file);
        assertTrue(Files.exists(file));
        assertTrue(loaded.allowBedSleeping);
        final String written = Files.readString(file);
        assertTrue(written.contains("\"campfireUnlitByDefault\": true"));
        assertTrue(written.contains("\"restTimeSpeed\": 20"));
        assertTrue(written.contains("\"campfireRestRadius\": 7.5"));
    }

    @Test
    void loadOrCreateNormalizesLegacyFile(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        Files.writeString(file, "{\"allowBedSleeping\":false}");

        final var loaded = ModConfig.loadOrCreate(file);

        assertFalse(loaded.allowBedSleeping);
        assertTrue(loaded.campfireUnlitByDefault);
        assertEquals(20L, loaded.restTimeSpeed);
        assertEquals(7.5D, loaded.campfireRestRadius, 0.0001D);
        final String normalized = Files.readString(file);
        assertTrue(normalized.contains("\"campfireUnlitByDefault\": true"));
        assertTrue(normalized.contains("\"restTimeSpeed\": 20"));
        assertTrue(normalized.contains("\"campfireRestRadius\": 7.5"));
    }

    @Test
    void loadOrCreateFallsBackOnMalformedFile(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        Files.writeString(file, "{broken");
        assertTrue(ModConfig.loadOrCreate(file).allowBedSleeping);
    }
}
