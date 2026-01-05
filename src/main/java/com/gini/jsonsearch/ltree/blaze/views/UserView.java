package com.gini.jsonsearch.ltree.blaze.views;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.FetchStrategy;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.gini.jsonsearch.ltree.persistence.entites.Address2;
import com.gini.jsonsearch.ltree.persistence.entites.Skills2;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.entites.UserSkill;
import com.gini.jsonsearch.ltree.persistence.enums.Level;

import java.util.List;
import java.util.UUID;

@EntityView(User2.class)
public record UserView(

        @IdMapping
        UUID id,
        String firstName,
        String lastName,
        @Mapping(fetch = FetchStrategy.MULTISET)
        List<AddressView> addresses,
        @Mapping(fetch = FetchStrategy.MULTISET)
        List<UserSkillView> skills,
        @Mapping(value = "skills")
        List<UserSkillView> skillsFiltered

) {

    @EntityView(Address2.class)
    record AddressView(
            @IdMapping
            UUID id,
            String street,
            String number
    ) {
    }

    @EntityView(UserSkill.class)
    record UserSkillView(
            @IdMapping
            UUID id,
            Level level,
            SkillsView skills2
    ) {
    }

    @EntityView(Skills2.class)
    record SkillsView(
            @IdMapping
            UUID id,
            String skillName
    ) {
    }

}
