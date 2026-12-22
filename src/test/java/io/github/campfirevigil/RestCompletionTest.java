package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class RestCompletionTest {
    private static final BlockPos A = new BlockPos(1, 64, 1);
    private static final BlockPos B = new BlockPos(2, 64, 2);

    @Test
    void morningWithoutActiveCampfiresLeavesEverythingLit() {
        final var state = new RestCompletionState();
        state.syncActive(Set.of());

        assertFalse(state.finishMorning());
        assertTrue(state.consumePendingExtinguish().isEmpty());
    }

    @Test
    void morningExtinguishesEveryCampfireStillInUse() {
        final var state = new RestCompletionState();
        state.syncActive(Set.of(A, B));

        assertTrue(state.finishMorning());
        assertEquals(Set.of(A, B), state.consumePendingExtinguish());
        assertTrue(state.consumePendingExtinguish().isEmpty());
    }

    @Test
    void leavingCampfireBeforeDawnPreventsItsExtinguish() {
        final var state = new RestCompletionState();
        state.syncActive(Set.of(A, B));
        state.syncActive(Set.of(A));

        assertTrue(state.finishMorning());
        assertEquals(Set.of(A), state.consumePendingExtinguish());
    }

    @Test
    void bedOnlyNightDoesNotQueueCampfires() {
        final var state = new RestCompletionState();
        state.syncActive(Set.of());

        assertFalse(state.finishMorning());
        assertTrue(state.consumePendingExtinguish().isEmpty());
    }

    @Test
    void cancelledNightClearsQueuedCampfires() {
        final var state = new RestCompletionState();
        state.syncActive(Set.of(A));
        state.cancelNight();

        assertFalse(state.finishMorning());
        assertTrue(state.consumePendingExtinguish().isEmpty());
    }
}
