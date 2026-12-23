package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CampfirePlacementStateTest {
    @Test
    void unlitByDefaultPlacesDryCampfireUnlit() {
        assertFalse(CampfirePlacementState.shouldBeLit(false, true));
    }

    @Test
    void litPlacementWorksAfterRuntimeConfigSwitch() {
        assertTrue(CampfirePlacementState.shouldBeLit(false, false));
    }

    @Test
    void waterloggedCampfireCannotStayLit() {
        assertFalse(CampfirePlacementState.shouldBeLit(true, false));
        assertFalse(CampfirePlacementState.shouldBeLit(true, true));
    }
}