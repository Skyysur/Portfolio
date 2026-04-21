package com.portfolio.particleshow;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum ShowType {
    VORTEX,
    HELIX,
    SUPERNOVA,
    GALAXY,
    PHOENIX,
    QUANTUM,
    RIFT,
    CATHEDRAL;

    public static Optional<ShowType> parse(String input) {
        return Arrays.stream(values())
                .filter(v -> v.name().equalsIgnoreCase(input))
                .findFirst();
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
