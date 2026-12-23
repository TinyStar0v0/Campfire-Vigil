package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import org.junit.jupiter.api.Test;

class CampfireVigilCommandTest {
    @Test
    void registersEveryConfigOption() {
        final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        CampfireVigilCommand.register(dispatcher);

        final var root = dispatcher.getRoot().getChild("campfirevigil");
        assertNotNull(root);
        assertNotNull(root.getChild("show"));
        assertNotNull(root.getChild("reload"));
        final var set = root.getChild("set");
        assertNotNull(set);
        assertNotNull(set.getChild("allowBedSleeping"));
        assertNotNull(set.getChild("restTimeSpeed"));
        assertNotNull(set.getChild("campfireUnlitByDefault"));
        assertNotNull(set.getChild("campfireRestRadius"));
    }

    @Test
    void commandFeedbackUsesTranslationKeys() throws IOException {
        final String source = Files.readString(
            Path.of("src", "main", "java", "io", "github", "campfirevigil", "CampfireVigilCommand.java")
        );
        assertTrue(source.contains("campfirevigil.command.reloaded"));
        assertTrue(source.contains("campfirevigil.command.set"));
        assertTrue(source.contains("campfirevigil.command.set_not_saved"));
    }
}