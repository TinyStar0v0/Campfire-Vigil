package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.GZIPInputStream;

import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

class ResourceNamespaceTest {
    @Test
    void resourcesDoNotContainOldNamespace() throws IOException {
        final Path root = Path.of("src", "main", "resources");
        try (final var paths = Files.walk(root)) {
            for (final Path path : paths.filter(Files::isRegularFile).toList()) {
                byte[] bytes = Files.readAllBytes(path);
                if (path.toString().endsWith(".nbt")) {
                    bytes = gunzip(bytes);
                }
                final String text = new String(bytes, StandardCharsets.ISO_8859_1);
                assertFalse(
                    text.contains("chronopyre"),
                    () -> path + " still contains the old namespace"
                );
            }
        }
    }

    @Test
    void structureTemplatesAreReadableMinecraftNbt() throws IOException {
        final Path root = Path.of("src", "main", "resources", "data", "campfirevigil", "structure");
        final List<Path> templates;
        try (final var paths = Files.walk(root)) {
            templates = paths.filter(path -> path.toString().endsWith(".nbt")).toList();
        }
        assertFalse(templates.isEmpty());
        for (final Path template : templates) {
            final var tag = NbtIo.readCompressed(template, NbtAccounter.unlimitedHeap());
            assertTrue(tag.contains("palette"), () -> template + " has no palette");
            assertTrue(tag.contains("blocks"), () -> template + " has no blocks");
        }
    }

    private static byte[] gunzip(byte[] bytes) throws IOException {
        try (final var input = new GZIPInputStream(new ByteArrayInputStream(bytes));
             final var output = new ByteArrayOutputStream()) {
            input.transferTo(output);
            return output.toByteArray();
        }
    }
}
