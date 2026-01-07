package com.gini.jsonsearch.ltree.cte.cte;

import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.JoinType;
import com.blazebit.persistence.view.EntityViewManager;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.enums.Level;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CteRepository {

    private final EntityManager entityManager;
    private final CriteriaBuilderFactory criteriaBuilderFactory;
    private final EntityViewManager entityViewManager;


    @Transactional
    public void doStuff() {

        CriteriaBuilder<UserCte> cb = criteriaBuilderFactory.create(entityManager, UserCte.class);

        List<String> targetPaths = List.of(
                "software.backend.java",
                "cloud.azure.aks",
                "cloud.aws.aws_s3",
                "ai.computer_vision.yolo"
        );

        StringBuilder scoreExprBuilder = new StringBuilder();
        for (int i = 0; i < targetPaths.size(); i++) {
            if (i > 0) scoreExprBuilder.append(" + ");

            // We use :pathX and wrap them in FUNCTION calls
            // Note: We use the function names you registered in your config
            scoreExprBuilder.append(String.format(
                    "MAX(CASE " +
                            // 1. Uses your 'ltree_isancestor' registration
                            "  WHEN FUNCTION('ltree_isancestor', s.path, :path%d) = true THEN 1.0 " +
                            // 2. CHANGE 'lca' TO 'ltree_lca' TO TRIGGER YOUR CUSTOM RENDERER
                            "  WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s.path, :path%d)) >= 2 THEN 0.4 " +
                            "  WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s.path, :path%d)) = 1 THEN 0.2 " +
                            "  ELSE 0 " +
                            "END)", i, i, i));
        }

        cb.with(UserCte.class)
                .from(User2.class, "user")
                .join("user.skills", "userSkills", JoinType.INNER)
                .leftJoin("userSkills.skills2", "s")
                .groupBy("user.id", "user.firstName")
                .bind("userId").select("user.id")
                .bind("firstName").select("user.firstName")
//                .bind("skillNumber").select("COUNT(userSkills.id)")
                .bind("score").select(scoreExprBuilder.toString())
                .end();

        for (int i = 0; i < targetPaths.size(); i++) {
            cb.setParameter("path" + i, targetPaths.get(i));
        }


        var x = cb.getResultList();


        System.out.println(x);

    }


    /**
     * IT COUNTS TO THE SCORE, ALL THE USERS SKILLS THAT MATCHES THE SEARCHED SKILL:
     * so basically if i look for cloud.aws.aws_s3 and gigel has cloud.aws.aws_s3 and cloud.aws.sns and cloud.aws.sql
     * it will get 1 for matching cloud.aws.aws_s3 and 0.4 for the other 2
     */
    @Transactional
    public void doStuff2() {
        List<String> targetPaths = List.of(
                "software.backend.java",
                "cloud.azure.aks",
                "cloud.aws.aws_s3",
                "ai.computer_vision.yolo"
        );

        CriteriaBuilder<UserCte> cb = criteriaBuilderFactory.create(entityManager, UserCte.class);

        // 1. Bind all paths at once as a virtual table
        cb.with(TargetPathCte.class)
                // Signature: Class<T> valueClass, String alias, Collection<T> values
                .fromValues(String.class, "v", targetPaths)
                .bind("path").select("v") // 'v' represents the string value from the collection
                .end();

        // 2. Build the main query using a CROSS JOIN to the targets
        cb.with(UserCte.class)
                .from(User2.class, "user")
                .join("user.skills", "userSkills", JoinType.INNER)
                .leftJoin("userSkills.skills2", "s")
                .from(TargetPathCte.class, "t") // Cross join with our CTE
                .groupBy("user.id", "user.firstName")
                .bind("userId").select("user.id")
                .bind("firstName").select("user.firstName")
                .bind("score").select(
                        """
                                SUM(
                                    (SELECT MAX(CASE
                                        WHEN FUNCTION('ltree_isancestor', s_inner.path, t.path) = true THEN 1.0
                                        WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s_inner.path, t.path)) >= 2 THEN 0.4
                                        WHEN FUNCTION('nlevel', FUNCTION('ltree_lca', s_inner.path, t.path)) = 1 THEN 0.2
                                        ELSE 0
                                    END)
                                    FROM user.skills us_inner
                                    JOIN us_inner.skills2 s_inner)
                                )
                                """)
                .end();

        var x = cb.getResultList();
        System.out.println(x);
    }

    /**
     * calculates only the max score for each skilled match
     * Ex: if we look for cloud.aws.aws_s3, and it matches it doesn't matter if the
     * user has other cloud skills
     */

    @Transactional
    public void doStuff3() {
        List<String> targetPaths = List.of(
                "software.backend.java",
                "cloud.azure.aks",
                "cloud.aws.aws_s3",
                "ai.computer_vision.yolo"
        );

        // Calculate count in Java to simplify the SQL math
        double pathCount = targetPaths.size();

        CriteriaBuilder<UserCte> cb = criteriaBuilderFactory.create(entityManager, UserCte.class);

        // 1. TargetPathCte - Defines what we are looking for
        cb.with(TargetPathCte.class)
                .fromValues(String.class, "v", targetPaths)
                .bind("path").select("v")
                .end();

        // 2. BestMatchCte - Finds the single best match for EACH requirement
        cb.with(BestMatchCte.class)
                .from(User2.class, "u")
                .join("u.skills", "us", JoinType.INNER)
                .join("us.skills2", "s", JoinType.INNER)
                .from(TargetPathCte.class, "t")
                .groupBy("u.id", "t.path")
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

        // 3. Final Query - Sums the best matches and divides by the total
        cb.with(UserCte.class)
                .from(BestMatchCte.class, "bm")
                .innerJoinOn(User2.class, "user")
                .on("user.id").eqExpression("bm.userId")
                .end()
                .groupBy("user.id", "user.firstName")
                .bind("userId").select("user.id")
                .bind("firstName").select("user.firstName")
                // Use the parameter here for the percentage math
                .bind("score").select("(SUM(bm.maxScore) / :totalPaths) * 100")
                .setParameter("totalPaths", pathCount)
                .orderByDesc("(SUM(bm.maxScore) / :totalPaths) * 100")
                .end();



        var results = cb.getResultList();
        results.forEach(user ->
                System.out.println(user.getFirstName() + " Match: " + user.getScore() + "%")
        );
    }

    // dynamic query
    @Transactional
    public List<UserCte> doStuff4(UserSearchCriteria criteria) {
        List<String> paths = criteria.targetPaths();
        double pathCount = paths.size();

        // Initialize the Factory
        CriteriaBuilder<UserCte> cb = criteriaBuilderFactory.create(entityManager, UserCte.class);

        // 1. TargetPathCte (Dynamic Values)
        cb.with(TargetPathCte.class)
                .fromValues(String.class, "v", paths)
                .bind("path").select("v")
                .end();

        // 2. BestMatchCte - Dynamic skill filtering
        var bestMatchCb = cb.with(BestMatchCte.class)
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
        var finalCb = cb.with(UserCte.class)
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

        var x =  cb.getResultList();
        return x;
    }

    public record UserSearchCriteria(
            List<String> targetPaths,
            Integer minSkillLevel,
//            boolean fetchAddresses,
            Boolean readyToWork
    ) {}

}
