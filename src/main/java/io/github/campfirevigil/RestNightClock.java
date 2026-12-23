package io.github.campfirevigil;

public final class RestNightClock {
    public record TickResult(boolean finished, Long newTime) {
        public static TickResult waiting() {
            return new TickResult(false, null);
        }
    }

    private final long dayLength;
    private long step;
    private long targetTime = -1L;

    public RestNightClock(long dayLength, long step) {
        this.dayLength = dayLength;
        this.step = Math.max(1L, step);
    }

    public void setStep(long step) {
        this.step = Math.max(1L, step);
    }

    public long step() {
        return this.step;
    }

    public TickResult tick(long currentTime, boolean enoughCombinedRest) {
        if (!enoughCombinedRest) {
            this.targetTime = -1L;
            return TickResult.waiting();
        }

        if (this.targetTime < 0L) {
            this.targetTime = currentTime + this.dayLength;
            this.targetTime -= this.targetTime % this.dayLength;
        }

        if (currentTime >= this.targetTime) {
            this.targetTime = -1L;
            return new TickResult(true, null);
        }

        final long newTime = Math.min(this.targetTime, currentTime + this.step);
        if (newTime >= this.targetTime) {
            this.targetTime = -1L;
            return new TickResult(true, newTime);
        }

        return new TickResult(false, newTime);
    }

    public boolean isAccelerating() {
        return this.targetTime >= 0L;
    }
}
