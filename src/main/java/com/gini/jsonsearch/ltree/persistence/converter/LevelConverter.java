package com.gini.jsonsearch.ltree.persistence.converter;

import com.gini.jsonsearch.ltree.persistence.enums.Level;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import static com.gini.jsonsearch.ltree.persistence.enums.Level.FOUR;
import static com.gini.jsonsearch.ltree.persistence.enums.Level.ONE;
import static com.gini.jsonsearch.ltree.persistence.enums.Level.THREE;
import static com.gini.jsonsearch.ltree.persistence.enums.Level.TWO;

@Converter
public class LevelConverter implements AttributeConverter<Level, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Level level) {
        if (level == null) return null;
        return switch (level) {
            case ONE -> 1;
            case TWO -> 2;
            case THREE -> 3;
            case FOUR -> 4;
        };

    }

    @Override
    public Level convertToEntityAttribute(Integer dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case 1 -> ONE;
            case 2 -> TWO;
            case 3 -> THREE;
            case 4 -> FOUR;
            default -> throw new IllegalArgumentException("Unknown database value: " + dbData);
        };

    }
}
