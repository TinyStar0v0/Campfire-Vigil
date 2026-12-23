package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class LanguageResourcesTest {
    private static final Path LANG_DIR = Path.of("src", "main", "resources", "assets", "campfirevigil", "lang");
    private static final List<String> REQUIRED = List.of(
        "en_us", "zh_cn", "ja_jp", "ko_kr", "es_es", "ru_ru"
    );
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?[a-zA-Z]");

    @Test
    void hasEveryRequestedLanguage() {
        for (final String locale : REQUIRED) {
            assertTrue(Files.exists(LANG_DIR.resolve(locale + ".json")), locale + ".json is missing");
        }
    }

    @Test
    void allLanguagesHaveMatchingKeysAndPlaceholders() throws IOException {
        final var english = translations(LANG_DIR.resolve("en_us.json"));
        final Set<String> requiredKeys = Set.of(
            "campfirevigil.command.reloaded",
            "campfirevigil.command.set",
            "campfirevigil.command.set_not_saved"
        );
        assertTrue(english.keySet().containsAll(requiredKeys));

        try (final var files = Files.list(LANG_DIR)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                final var translated = translations(file);
                assertEquals(english.keySet(), translated.keySet(), file.getFileName() + " has different keys");
                for (final String key : english.keySet()) {
                    assertEquals(
                        placeholders(english.get(key)),
                        placeholders(translated.get(key)),
                        file.getFileName() + " has mismatched placeholders for " + key
                    );
                }
            }
        }
    }

    @Test
    void requestedLanguagesHaveTranslatedRestFeedback() throws IOException {
        for (final String locale : REQUIRED) {
            final String json = Files.readString(LANG_DIR.resolve(locale + ".json"));
            assertFalse(json.contains("campfirevigil.rest.unlit\": \"\""), locale);
        }
    }

    private static Map<String, String> translations(Path file) throws IOException {
        final var object = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        final var result = object.entrySet().stream().collect(Collectors.toMap(
            Map.Entry::getKey,
            entry -> entry.getValue().getAsString()
        ));
        for (final var entry : result.entrySet()) {
            assertFalse(entry.getKey().isBlank(), file + " has a blank key");
            assertFalse(entry.getValue().isBlank(), file + " has a blank translation for " + entry.getKey());
        }
        return result;
    }

    private static Set<String> placeholders(String value) {
        final var result = new HashSet<String>();
        final var matcher = PLACEHOLDER.matcher(value);
        while (matcher.find()) {
            result.add(matcher.group());
        }
        return result;
    }
}