package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RestNightClockTest {
    @Test
    void advancesNightByConfiguredSpeedUntilDawn() {
        final var clock = new RestNightClock(24000L, 5L);

        final var first = clock.tick(13000L, true);
        assertFalse(first.finished());
        assertEquals(13005L, first.newTime());

        final var last = clock.tick(23998L, true);
        assertTrue(last.finished());
        assertEquals(24000L, last.newTime());
    }

    @Test
    void speedCanBeChangedToTwentyTimesPerTick() {
        final var clock = new RestNightClock(24000L, 20L);

        final var first = clock.tick(13000L, true);

        assertEquals(13020L, first.newTime());
    }

    @Test
    void speedCanBeChangedAtRuntime() {
        final var clock = new RestNightClock(24000L, 5L);
        clock.tick(13000L, true);
        clock.setStep(20L);

        assertEquals(13025L, clock.tick(13005L, true).newTime());
    }

    @Test
    void finishesWhenAnotherSleepMechanismJumpsClockToDawn() {
        final var clock = new RestNightClock(24000L, 20L);
        clock.tick(13000L, true);

        final var result = clock.tick(24000L, true);

        assertTrue(result.finished());
        assertNull(result.newTime());
    }

    @Test
    void insufficientCombinedRestCancelsPendingAcceleration() {
        final var clock = new RestNightClock(24000L, 20L);
        assertFalse(clock.tick(13000L, true).finished());
        assertFalse(clock.tick(13001L, false).finished());
        assertFalse(clock.tick(24000L, false).finished());
    }

    @Test
    void bedOnlyNightNeverStartsAcceleration() {
        final var clock = new RestNightClock(24000L, 20L);
        assertFalse(clock.tick(23998L, false).finished());
    }
}
