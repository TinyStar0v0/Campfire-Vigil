package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RestInteractionTest {
    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void emptyMainHandCanStartResting() {
        assertTrue(RestInteraction.canStartResting(ItemStack.EMPTY));
    }

    @Test
    void flintAndSteelIsLeftForNormalItemInteraction() {
        assertFalse(RestInteraction.canStartResting(new ItemStack(Items.FLINT_AND_STEEL)));
    }

    @Test
    void otherItemsAreLeftForNormalItemInteraction() {
        assertFalse(RestInteraction.canStartResting(new ItemStack(Items.STICK)));
    }
}
