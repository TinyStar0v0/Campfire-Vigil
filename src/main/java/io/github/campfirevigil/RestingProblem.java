package io.github.campfirevigil;

import net.minecraft.network.chat.Component;

public enum RestingProblem {
    ALREADY_RESTING("campfirevigil.rest.already_resting"),
    IMPOSSIBLE("campfirevigil.rest.impossible"),
    NOT_POSSIBLE_NOW("campfirevigil.rest.not_possible_now"),
    NOT_ALLOWED_IN_DIMENSION("campfirevigil.rest.not_allowed_in_dimension"),
    UNLIT("campfirevigil.rest.unlit");

    public final Component message;

    RestingProblem(String key) {
        this.message = Component.translatable(key);
    }
}

