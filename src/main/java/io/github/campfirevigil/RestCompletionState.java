package io.github.campfirevigil;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;

public final class RestCompletionState {
    private final Set<BlockPos> active = new HashSet<>();
    private final Set<BlockPos> pending = new HashSet<>();

    public void syncActive(Set<BlockPos> campfires) {
        this.active.clear();
        this.active.addAll(campfires);
    }

    public boolean finishMorning() {
        if (this.active.isEmpty()) {
            return false;
        }
        this.pending.addAll(this.active);
        this.active.clear();
        return true;
    }

    public Set<BlockPos> consumePendingExtinguish() {
        final var result = Set.copyOf(this.pending);
        this.pending.clear();
        return result;
    }

    public void cancelNight() {
        this.active.clear();
        this.pending.clear();
    }
}
