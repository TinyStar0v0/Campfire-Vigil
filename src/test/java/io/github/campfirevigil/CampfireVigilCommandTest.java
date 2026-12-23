package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertNotNull;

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
}
