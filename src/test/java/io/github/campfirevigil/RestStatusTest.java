package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class RestStatusTest {
    private static final BlockPos A = new BlockPos(10, 64, 10);

    @Test
    void bedsAndCampfiresCountTogetherForSleepPercentage() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeAwake()
        ), false);

        assertEquals(4, status.activePlayers());
        assertEquals(2, status.bedSleepers());
        assertEquals(1, status.campfireResters());
        assertEquals(3, status.amountResting());
        assertTrue(status.areEnoughResting(75));
        assertFalse(status.areEnoughResting(100));
    }

    @Test
    void bedOnlyChangesDoNotAnnounceWhenBedRestModeIsDisabled() {
        final var status = new RestStatus();
        assertFalse(status.update(List.of(RestStatus.Participant.activeBedSleeper()), false));
        assertFalse(status.update(List.of(
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeBedSleeper()
        ), false));
    }

    @Test
    void bedOnlyChangesAnnounceWhenBedRestModeIsEnabled() {
        final var status = new RestStatus();
        assertTrue(status.update(List.of(RestStatus.Participant.activeBedSleeper()), true));
    }

    @Test
    void campfireActivityAndBedParticipationTriggerAnnouncement() {
        final var status = new RestStatus();
        assertTrue(status.update(List.of(RestStatus.Participant.activeCampfireRester(A)), false));
        assertTrue(status.update(List.of(
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeBedSleeper()
        ), false));
    }

    @Test
    void lastCampfireLeavingTriggersCancelUpdate() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeCampfireRester(A)), false);
        assertTrue(status.update(List.of(RestStatus.Participant.activeBedSleeper()), false));

        assertEquals(0, status.campfireResters());
        assertTrue(status.activeCampfirePositions().isEmpty());
    }

    @Test
    void switchingBetweenBedAndCampfireKeepsRestingCountValid() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeBedSleeper()), true);
        assertEquals(1, status.amountResting());

        status.update(List.of(RestStatus.Participant.activeCampfireRester(A)), true);
        assertEquals(1, status.amountResting());
        assertEquals(1, status.campfireResters());
    }

    @Test
    void spectatorsDoNotCount() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeSpectator()
        ), false);

        assertEquals(1, status.activePlayers());
        assertEquals(1, status.amountResting());
    }

    @Test
    void percentageRoundsUp() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeAwake(),
            RestStatus.Participant.activeAwake(),
            RestStatus.Participant.activeAwake()
        ), false);

        assertEquals(2, status.restersNeeded(50));
    }
}
