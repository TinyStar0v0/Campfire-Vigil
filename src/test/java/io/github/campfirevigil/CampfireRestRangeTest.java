package io.github.campfirevigil;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CampfireRestRangeTest {
    @Test
    void usesSphericalDistanceRatherThanBlockBox() {
        assertTrue(CampfireRestRange.isWithin(3.0D, 4.0D, 0.0D, 5.0D));
        assertFalse(CampfireRestRange.isWithin(4.0D, 4.0D, 0.0D, 5.0D));
    }

    @Test
    void upperHemisphereOnly() {
        assertTrue(CampfireRestRange.isWithin(0.0D, 0.5D, 0.0D, 5.0D));
        assertFalse(CampfireRestRange.isWithin(0.0D, -0.1D, 0.0D, 5.0D));
    }

    @Test
    void radiusBoundaryIsInclusive() {
        assertTrue(CampfireRestRange.isWithin(0.0D, 7.5D, 0.0D, 7.5D));
    }
}
