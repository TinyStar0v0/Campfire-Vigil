package io.github.campfirevigil;

public final class CampfireRestRange {
    private CampfireRestRange() {
    }

    public static boolean isWithin(double dx, double dy, double dz, double radius) {
        if (dy < 0.0D) {
            return false;
        }
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }
}
