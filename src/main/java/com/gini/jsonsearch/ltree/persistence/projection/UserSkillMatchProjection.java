package com.gini.jsonsearch.ltree.persistence.projection;

import java.util.UUID;

public interface UserSkillMatchProjection {

    UUID getId();
    String getFirstName();
    String getLastName();
    String getAllSkills();
    Double getTotalWeight();
    Integer getMatchPercentage();
}
