package com.gini.jsonsearch.ltree.cte.viewsAndCte;


import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.EntityViewRoot;
import com.blazebit.persistence.view.FetchStrategy;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.blazebit.persistence.view.With;
import com.gini.jsonsearch.ltree.cte.cte.UserCte;
import com.gini.jsonsearch.ltree.persistence.entites.Address2;
import com.gini.jsonsearch.ltree.persistence.entites.Skills2;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.entites.UserSkill;
import com.gini.jsonsearch.ltree.persistence.enums.Level;

import java.util.List;
import java.util.UUID;

@EntityView(User2.class)
@With(UserCteProvider.class)
@EntityViewRoot(name= "x", entity = UserCte.class, condition = "userId =  VIEW(id)")
public record UserDto(

        @IdMapping
        UUID id,
        String firstName,
        String lastName,
        @Mapping("x.score")
        double score,
        @Mapping(fetch = FetchStrategy.MULTISET)
        List<AddressDto> addresses,
        @Mapping(fetch = FetchStrategy.MULTISET)
        List<UserSkillDto> skills
) {

    @EntityView(Address2.class)
    public record AddressDto(
            @IdMapping
            UUID id,
            String street,
            String number
    ) {
    }

    @EntityView(UserSkill.class)
    public record UserSkillDto(
            @IdMapping
            UUID id,
            Level level,
            SkillsDto skills2
    ) {
    }

    @EntityView(Skills2.class)
    public record SkillsDto(
            @IdMapping
            UUID id,
            String skillName,
            String path
    ) {
    }


}
