package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class MixinConfigTest {
    @Test
    void usesConfigurableCampfireUnlitMixinAndNotBedBlockingMixin() throws Exception {
        final String config = Files.readString(Path.of("src/main/resources/campfirevigil.mixins.json"));
        assertTrue(config.contains("\"CampfireUnlitByDefault\""));
        assertFalse(config.contains("\"DisableSleeping\""));
    }
}
