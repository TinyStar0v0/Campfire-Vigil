package io.github.campfirevigil;

import net.minecraft.world.item.ItemStack;

public final class RestInteraction {
    private RestInteraction() {
    }

    public static boolean canStartResting(ItemStack mainHand) {
        return mainHand.isEmpty();
    }
}
