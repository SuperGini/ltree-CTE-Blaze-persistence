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

}
