package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class RestStatusTest {
    private static final BlockPos A = new BlockPos(10, 64, 10);
    private static final BlockPos B = new BlockPos(20, 64, 20);

    @Test
    void bedsAndCampfiresCountTogetherForSleepPercentage() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeAwake()
        ));

        assertEquals(4, status.activePlayers());
        assertEquals(2, status.bedSleepers());
        assertEquals(1, status.campfireResters());
        assertEquals(3, status.amountResting());
        assertTrue(status.areEnoughResting(75));
        assertFalse(status.areEnoughResting(100));
    }

    @Test
    void spectatorsDoNotCount() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeSpectator()
        ));

        assertEquals(1, status.activePlayers());
        assertEquals(1, status.amountResting());
    }

    @Test
    void bedOnlyChangesDoNotTriggerCampfireAnnouncement() {
        final var status = new RestStatus();
        assertFalse(status.update(List.of(RestStatus.Participant.activeBedSleeper())));
        assertFalse(status.update(List.of(RestStatus.Participant.activeBedSleeper(), RestStatus.Participant.activeBedSleeper())));
    }

    @Test
    void campfireActivityAndBedParticipationTriggerAnnouncement() {
        final var status = new RestStatus();
        assertTrue(status.update(List.of(RestStatus.Participant.activeCampfireRester(A))));
        assertTrue(status.update(List.of(
            RestStatus.Participant.activeCampfireRester(A),
            RestStatus.Participant.activeBedSleeper()
        )));
        assertEquals(Set.of(A), status.activeCampfirePositions());
    }

    @Test
    void lastCampfireLeavingTriggersCancelUpdate() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeCampfireRester(A)));
        assertTrue(status.update(List.of(RestStatus.Participant.activeBedSleeper())));

        assertEquals(0, status.campfireResters());
        assertTrue(status.activeCampfirePositions().isEmpty());
    }

    @Test
    void percentageRoundsUp() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeAwake(),
            RestStatus.Participant.activeAwake(),
            RestStatus.Participant.activeAwake()
        ));

        assertEquals(2, status.restersNeeded(50));
    }
}
