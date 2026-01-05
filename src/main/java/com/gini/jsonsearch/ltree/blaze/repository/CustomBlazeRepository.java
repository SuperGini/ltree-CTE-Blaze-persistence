package com.gini.jsonsearch.ltree.blaze.repository;

import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import com.gini.jsonsearch.criteria.cariers.UserRequest;
import com.gini.jsonsearch.ltree.blaze.views.User2View;
import com.gini.jsonsearch.ltree.blaze.views.UserScoreCTE;
import com.gini.jsonsearch.ltree.blaze.views.UserView;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.entites.UserSkill;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CustomBlazeRepository {

    private final EntityManager entityManager;
    private final CriteriaBuilderFactory criteriaBuilderFactory;
    private final EntityViewManager entityViewManager;

    public List<User2View> findUser2Views(UserRequest userRequest) {

        CriteriaBuilder<User2> cb = criteriaBuilderFactory.create(entityManager, User2.class);

        EntityViewSetting<User2View, CriteriaBuilder<User2View>> setting =
                EntityViewSetting.create(User2View.class );

        setting.fetch("firstName");
        setting.fetch("lastName");

        if (userRequest.level() != null) {
            setting.fetch("skillsFiltered");
            cb.where("skills.level").eq(userRequest.level());

        }

        if (userRequest.address() != null) {
            setting.fetch("addresses");
        }

        if (userRequest.skills() != null && userRequest.level() == null) {
            setting.fetch("skills");

        }

        var x = entityViewManager.applySetting(setting, cb)
                .getResultList();

        return x;
    }

    public List<UserView> findUserViews3(UserRequest userRequest) {

        CriteriaBuilder<User2> cb = criteriaBuilderFactory.create(entityManager, User2.class);

        EntityViewSetting<UserView, CriteriaBuilder<UserView>> setting =
                EntityViewSetting.create(UserView.class );

        setting.fetch("firstName");
        setting.fetch("lastName");

        //⚠️ if we return skills and addresses as records => cartesian product
        if (userRequest.level() != null) {
            setting.fetch("skillsFiltered"); //return the skills as records from the database so it can be filtered
            cb.where("skills.level").eq(userRequest.level());

        }

        if (userRequest.address() != null) {
            setting.fetch("addresses");
        }

        if (userRequest.skills() != null && userRequest.level() == null) {
            setting.fetch("skills"); //return skills as json

        }

        var x = entityViewManager.applySetting(setting, cb)
                .getResultList();

        return x;
    }









    public List<UserScoreCTE> findMatchingUsers(
            int pathCount,
            String[] targetPaths,
            int limit) {

        // 1. Create the Main Criteria Builder
        CriteriaBuilder<UserScoreCTE> cb = criteriaBuilderFactory.create(entityManager, UserScoreCTE.class);

        // 2. Define and Bind the CTE
        cb.with(UserScoreCTE.class, false)
                .from(UserSkill.class, "us")
                .bind("userId").select("us.user2.id")
                .bind("totalWeight").select(
                        "SUM(FUNCTION('score_ltree', us.skills2.path, FUNCTION('cast_ltree_array', :targetPaths)))"
                )
                .groupBy("us.user2.id")
                .setParameter("targetPaths", String.join(",", targetPaths))
                .end()
                .orderByDesc("totalWeight")
                .setMaxResults(limit);

        // 3. Execute and return

        return cb.getResultList();
    }


}
