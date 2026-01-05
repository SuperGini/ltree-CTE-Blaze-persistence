package com.gini.jsonsearch.ltree.blaze.views.converter;

import com.blazebit.persistence.view.spi.type.BasicUserType;
import com.gini.jsonsearch.ltree.persistence.enums.Level;

public class LevelViewTypeConverter implements BasicUserType<Level> {

    @Override
    public Level fromString(CharSequence sequence) {
        if (sequence == null) return null;
        int val = Integer.parseInt(sequence.toString());
        return switch (val) {
            case 1 -> Level.ONE;
            case 2 -> Level.TWO;
            case 3 -> Level.THREE;
            case 4 -> Level.FOUR;
            default -> throw new IllegalArgumentException("Unknown level value: " + val);
        };
    }

    @Override
    public String toStringExpression(String expression) {
        return expression;
    }


    // Since Enums are immutable, we can return the object itself
    @Override
    public Level deepClone(Level level) {
        return level;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public boolean supportsDirtyChecking() {
        return false;
    }

    @Override
    public boolean isDeepEqual(Level o1, Level o2) {
        return o1 == o2;
    }

    @Override
    public int hashCode(Level level) {
        return level == null ? 0 : level.hashCode();
    }

    @Override
    public boolean shouldPersist(Level entity) {
        return false;
    }

    @Override
    public String[] getDirtyProperties(Level object) {
        return new String[0];
    }

    @Override
    public boolean supportsDirtyTracking() {
        return false;
    }

    @Override
    public boolean supportsDeepEqualChecking() {
        return false;
    }

    @Override
    public boolean supportsDeepCloning() {
        return false;
    }

    @Override
    public boolean isEqual(Level object1, Level object2) {
        return object1 == object2;
    }
}
