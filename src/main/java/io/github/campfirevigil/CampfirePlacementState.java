package io.github.campfirevigil;

public final class CampfirePlacementState {
    private CampfirePlacementState() {
    }

    public static boolean shouldBeLit(boolean waterlogged, boolean unlitByDefault) {
        return !waterlogged && !unlitByDefault;
    }
}