package io.github.campfirevigil;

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
    void bedsCanBeDisabledInJson() {
        final var config = ModConfig.fromJson("{\"allowBedSleeping\":false}");
        assertFalse(config.allowBedSleeping);
    }

    @Test
    void missingOrBrokenJsonFallsBackToBedEnabled() {
        assertTrue(ModConfig.fromJson("{}").allowBedSleeping);
        assertTrue(ModConfig.fromJson("not json").allowBedSleeping);
    }

    @Test
    void serializesTheBedOption() {
        final var config = new ModConfig();
        config.allowBedSleeping = false;
        assertTrue(config.toJson().contains("\"allowBedSleeping\": false"));
    }

    @Test
    void loadOrCreateWritesDefaults(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        final var loaded = ModConfig.loadOrCreate(file);
        assertTrue(Files.exists(file));
        assertTrue(loaded.allowBedSleeping);
        assertTrue(Files.readString(file).contains("\"allowBedSleeping\": true"));
    }

    @Test
    void loadOrCreateReadsExistingOption(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        Files.writeString(file, "{\"allowBedSleeping\":false}");
        assertFalse(ModConfig.loadOrCreate(file).allowBedSleeping);
    }

    @Test
    void loadOrCreateFallsBackOnMalformedFile(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("campfirevigil.json");
        Files.writeString(file, "{broken");
        assertTrue(ModConfig.loadOrCreate(file).allowBedSleeping);
    }
}
