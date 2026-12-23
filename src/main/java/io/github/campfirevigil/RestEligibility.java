package io.github.campfirevigil;

public final class RestEligibility {
    private RestEligibility() {
    }

    public static boolean canAccelerate(RestStatus status, boolean bedRestMode, int sleepingPercentage) {
        if (!status.areEnoughResting(sleepingPercentage)) {
            return false;
        }
        return bedRestMode || status.campfireResters() > 0;
    }
}
