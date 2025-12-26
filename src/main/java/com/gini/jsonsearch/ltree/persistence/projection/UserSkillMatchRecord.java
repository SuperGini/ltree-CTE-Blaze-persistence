package com.gini.jsonsearch.ltree.persistence.projection;

import java.math.BigDecimal;
import java.util.UUID;

public record UserSkillMatchRecord(
        UUID id,
        String firstName,
        String lastName,
        BigDecimal totalWeight,
        BigDecimal matchPercentage,
        String userSkills,
        String addresses

) {
}
