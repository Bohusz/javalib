package io.github.bohusz.javalib.chronology.frenchrevolutionary;

import java.time.chrono.Era;

public enum FrenchRevolutionaryEra implements Era {
    REPUBLIC(1);

    private final int value;

    FrenchRevolutionaryEra(int value) {
        this.value = value;
    }

    public static FrenchRevolutionaryEra of(int value) {
        if (value != REPUBLIC.value) {
            throw new IllegalArgumentException("Unsupported era value: " + value);
        }
        return REPUBLIC;
    }

    @Override
    public int getValue() {
        return value;
    }
}
