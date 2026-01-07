package com.gini.jsonsearch.ltree.persistence.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Level {

    ONE(1),
    TWO(2),
    THREE(3),
    FOUR(4);

    private final int value;

    public static Level fromInt(int val) {
        return switch (val) {
            case 1 -> ONE;
            case 2 -> TWO;
            case 3 -> THREE;
            case 4 -> FOUR;
            default -> throw new IllegalArgumentException("Unknown level: " + val);
        };
    }

}
