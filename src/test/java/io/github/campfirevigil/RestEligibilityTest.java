package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class RestEligibilityTest {
    private static final BlockPos A = new BlockPos(4, 64, 4);

    @Test
    void campfireRestCanAccelerateWithNormalBeds() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeCampfireRester(A)), false);
        assertTrue(RestEligibility.canAccelerate(status, false, 100));
    }

    @Test
    void bedOnlyDoesNotAccelerateWithNormalBeds() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeBedSleeper()), false);
        assertFalse(RestEligibility.canAccelerate(status, false, 100));
    }

    @Test
    void bedOnlyAcceleratesWhenNormalBedUseIsDisabled() {
        final var status = new RestStatus();
        status.update(List.of(RestStatus.Participant.activeBedSleeper()), true);
        assertTrue(RestEligibility.canAccelerate(status, true, 100));
    }

    @Test
    void mixedParticipantsCountTogetherWhenNormalBedUseIsDisabled() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeCampfireRester(A)
        ), true);
        assertTrue(RestEligibility.canAccelerate(status, true, 100));
    }

    @Test
    void thresholdStillApplies() {
        final var status = new RestStatus();
        status.update(List.of(
            RestStatus.Participant.activeBedSleeper(),
            RestStatus.Participant.activeAwake()
        ), true);
        assertFalse(RestEligibility.canAccelerate(status, true, 100));
    }
}
