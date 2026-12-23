package io.github.campfirevigil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public final class RestStatus {
    public record Participant(boolean spectator, boolean bedSleeper, BlockPos campfirePos) {
        public static Participant activeSpectator() { return new Participant(true, false, null); }
        public static Participant activeBedSleeper() { return new Participant(false, true, null); }
        public static Participant activeCampfireRester(BlockPos pos) { return new Participant(false, false, pos); }
        public static Participant activeAwake() { return new Participant(false, false, null); }
    }

    private int activePlayers;
    private int bedSleepers;
    private int campfireResters;
    private int restingPlayers;
    private final Map<BlockPos, Integer> restPositions = new HashMap<>();

    public int activePlayers() { return this.activePlayers; }
    public int bedSleepers() { return this.bedSleepers; }
    public int campfireResters() { return this.campfireResters; }
    public int amountResting() { return this.restingPlayers; }
    public Set<BlockPos> activeCampfirePositions() { return Set.copyOf(this.restPositions.keySet()); }
    public boolean areEnoughResting(int percentage) { return this.restingPlayers >= this.restersNeeded(percentage); }
    public int restersNeeded(int percentage) { return Math.max(1, Mth.ceil((float) (this.activePlayers * percentage) / 100.0F)); }

    public void removeAllResters() {
        this.bedSleepers = 0;
        this.campfireResters = 0;
        this.restingPlayers = 0;
        this.restPositions.clear();
    }

    public boolean update(List<Participant> players, boolean bedRestMode) {
        final var prevActive = this.activePlayers;
        final var prevBed = this.bedSleepers;
        final var prevCampfire = this.campfireResters;
        final var prevResting = this.restingPlayers;

        this.activePlayers = 0;
        this.bedSleepers = 0;
        this.campfireResters = 0;
        this.restingPlayers = 0;
        this.restPositions.clear();

        for (final var player : players) {
            if (player.spectator()) {
                continue;
            }
            this.activePlayers++;
            if (player.bedSleeper()) {
                this.bedSleepers++;
                this.restingPlayers++;
            }
            if (player.campfirePos() != null) {
                this.campfireResters++;
                this.restingPlayers++;
                this.restPositions.merge(player.campfirePos(), 1, Integer::sum);
            }
        }

        final boolean hadCustomRest = prevCampfire > 0 || (bedRestMode && prevBed > 0);
        final boolean hasCustomRest = this.campfireResters > 0 || (bedRestMode && this.bedSleepers > 0);
        if (!hadCustomRest && !hasCustomRest) {
            return false;
        }

        return prevActive != this.activePlayers
            || prevBed != this.bedSleepers
            || prevCampfire != this.campfireResters
            || prevResting != this.restingPlayers;
    }
}
