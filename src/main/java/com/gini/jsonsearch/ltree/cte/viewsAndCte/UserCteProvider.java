package com.gini.jsonsearch.ltree.cte.viewsAndCte;

import com.blazebit.persistence.CTEBuilder;
import com.blazebit.persistence.JoinType;
import com.blazebit.persistence.view.CTEProvider;
import com.gini.jsonsearch.ltree.cte.cte.BestMatchCte;
import com.gini.jsonsearch.ltree.cte.cte.CteRepository;
import com.gini.jsonsearch.ltree.cte.cte.TargetPathCte;
import com.gini.jsonsearch.ltree.cte.cte.UserCte;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.enums.Level;

import java.util.List;
import java.util.Map;

public class UserCteProvider implements CTEProvider {

    @Override
    public void applyCtes(CTEBuilder<?> builder, Map<String, Object> optionalParameters) {

        CteRepository.UserSearchCriteria criteria = (CteRepository.UserSearchCriteria) optionalParameters.get("criteria");

        List<String> paths = criteria.targetPaths();
        double pathCount = paths.size();

        // Initialize the Factory
//        CriteriaBuilder<UserCte> cb = criteriaBuilderFactory.create(entityManager, UserCte.class);

        // 1. TargetPathCte (Dynamic Values)
        builder.with(TargetPathCte.class)
                .fromValues(String.class, "v", paths)
                .bind("path").select("v")
                .end();

        // 2. BestMatchCte - Dynamic skill filtering
        var bestMatchCb = builder.with(BestMatchCte.class)
                .from(User2.class, "u")
                .join("u.skills", "us", JoinType.INNER)
                .join("us.skills2", "s", JoinType.INNER)
                .from(TargetPathCte.class, "t");

        // DYNAMIC FILTER: UserSkill Level
        if (criteria.minSkillLevel() != null) {
            // Convert Integer to Level enum so Hibernate is happy
            Level levelEnum = Level.fromInt(criteria.minSkillLevel());
            bestMatchCb.where("us.level").ge(levelEnum);
        }

        bestMatchCb.groupBy("u.id", "t.path")
                .bind("userId").select("u.id")
                .bind("targetPath").select("t.path")
                .bind("maxScore").select("""
                MAX(CASE
                    WHEN FUNCTION('ltree_isancestor', s.path, t.path) = true THEN 1.0
                    WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s.path, t.path)) >= 2 THEN 0.4
                    WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s.path, t.path)) = 1 THEN 0.2
                    ELSE 0
                END)
            """)
                .end();

        // 3. Final Query - Dynamic User filtering and Joins
        var finalCb = builder.with(UserCte.class)
                .from(BestMatchCte.class, "bm")
                .innerJoinOn(User2.class, "user")
                .on("user.id").eqExpression("bm.userId")
                .end();

        // DYNAMIC FILTER: readyToWork
        if (criteria.readyToWork() != null) {
            finalCb.where("user.readyToWork").eq(criteria.readyToWork());
        }

//        // DYNAMIC FETCH: Addresses
//        if (criteria.fetchAddresses()) {
//            // Note: To see addresses in the result, you'd need to add them to UserCte
//            // or use a Setting/EntityView. Since UserCte is a flat entity,
//            // we usually fetch them via EntityViews for complex mappings.
//            finalCb.fetch("user.addresses");
//        }

        finalCb.groupBy("user.id", "user.firstName")
                .bind("userId").select("user.id")
                .bind("firstName").select("user.firstName")
                .bind("score").select("(SUM(bm.maxScore) / :totalPaths) * 100")
                .setParameter("totalPaths", pathCount)
                .orderByDesc("(SUM(bm.maxScore) / :totalPaths) * 100")
                .end();


    }
}
