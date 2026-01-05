package com.gini.jsonsearch.ltree.blaze.views;

import com.blazebit.persistence.WhereBuilder;
import com.blazebit.persistence.view.AttributeFilter;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.FetchStrategy;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.blazebit.persistence.view.ViewFilter;
import com.blazebit.persistence.view.ViewFilterProvider;
import com.blazebit.persistence.view.filter.EqualFilter;
import com.gini.jsonsearch.ltree.persistence.entites.Address2;
import com.gini.jsonsearch.ltree.persistence.entites.Skills2;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.entites.UserSkill;
import com.gini.jsonsearch.ltree.persistence.enums.Level;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@EntityView(User2.class)
//@ViewFilter(name = "levelFilter", value = User2View.LevelFilterProvider.class)
public interface User2View {

    @IdMapping
    UUID getId();

    String getFirstName();

    String getLastName();

    @Mapping(fetch = FetchStrategy.MULTISET)
    List<Address2View> getAddresses();

    @Mapping(fetch = FetchStrategy.MULTISET)
    List<UserSkillView> getSkills();

    @Mapping(value = "skills")
    List<UserSkillView> getSkillsFiltered();

    @EntityView(Address2.class)
    interface Address2View {
        @IdMapping
        UUID getId();

        String getStreet();

        String getNumber();
    }

    @EntityView(UserSkill.class)
    interface UserSkillView {
        @IdMapping
        UUID getId();

        Level getLevel();

        Skills2View getSkills2();


    }

    @EntityView(Skills2.class)
    interface Skills2View {
        @IdMapping
        UUID getId();

        String getSkillName();
    }


    class LevelFilterProvider extends ViewFilterProvider {



        @Override
        public <T extends WhereBuilder<T>> T apply(T whereBuilder) {
            return whereBuilder.where("skills.level").eq(Level.ONE);
        }
    }



}


