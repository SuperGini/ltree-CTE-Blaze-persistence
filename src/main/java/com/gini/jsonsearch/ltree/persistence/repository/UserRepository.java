package com.gini.jsonsearch.ltree.persistence.repository;

import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.projection.UserSkillMatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User2, UUID> {

    @Query(value = """
            WITH user_target_matches AS (
                SELECT
                    us.user2_id,
                    target.path AS target_path,
                    MAX(CASE
                            WHEN s.path <@ target.path THEN 1.0
                            WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                            WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                            ELSE 0
                        END) AS best_weight,
                    MAX(CASE WHEN s.path <@ target.path THEN 1.0 ELSE 0 END) AS is_exact
                FROM user_skill us
                         JOIN skills2 s ON us.skills2_id = s.id
                         CROSS JOIN unnest(CAST(:targetPaths AS ltree[])) AS target(path)
                GROUP BY us.user2_id, target.path
            ),
            user_scores AS (
                SELECT
                    user2_id,
                    SUM(best_weight) AS total_weight,
                    SUM(is_exact) AS exact_weight
                FROM user_target_matches
                GROUP BY user2_id
                HAVING SUM(best_weight) > 0
            ),
            user_skill_details AS (
                -- collect objects containing name and level
                SELECT
                    us.user2_id,
                    JSONB_AGG(JSONB_BUILD_OBJECT('skillName', s.skill_name, 'skillLevel', us.level)) AS skill_json
                FROM user_skill us
                         JOIN skills2 s ON us.skills2_id = s.id
                WHERE us.user2_id IN (SELECT user2_id FROM user_scores)
                GROUP BY us.user2_id
            ),
            user_address_details AS (
                    -- Aggregate addresses into JSON
                    SELECT
                        user2_id,
                        JSONB_AGG(JSONB_BUILD_OBJECT('street', street, 'number', number)) AS address_json
                    FROM address2
                    WHERE user2_id IN (SELECT user2_id FROM user_scores)
                    GROUP BY user2_id
            )
            SELECT
                u.id,
                u.first_name AS firstName,
                u.last_name AS lastName,
                sc.total_weight AS totalWeight,
                ROUND((sc.exact_weight / :pathCount) * 100) AS matchPercentage,
                sl.skill_json AS userSkills,
                ad.address_json AS addresses
            FROM user2 u
                     JOIN user_scores sc ON u.id = sc.user2_id
                     JOIN user_skill_details sl ON u.id = sl.user2_id
                     LEFT JOIN user_address_details ad ON u.id = ad.user2_id
            ORDER BY matchPercentage DESC, totalWeight DESC, u.last_name ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<UserSkillMatchRecord> findTopMatchingUsers(String[] targetPaths, int pathCount, int limit);

    @Query(value = """
            WITH user_target_matches AS (
                SELECT
                    us.user2_id,
                    target.path AS target_path,
                    MAX(CASE
                            WHEN s.path <@ target.path THEN 1.0
                            WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                            WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                            ELSE 0
                        END) AS best_weight,
                    MAX(CASE WHEN s.path <@ target.path THEN 1.0 ELSE 0 END) AS is_exact
                FROM user_skill us
                         JOIN skills2 s ON us.skills2_id = s.id
                         CROSS JOIN unnest(CAST(:targetPaths AS ltree[])) AS target(path)
                GROUP BY us.user2_id, target.path
            ),
            user_scores AS (
                SELECT
                    user2_id,
                    SUM(best_weight) AS total_weight,
                    SUM(is_exact) AS exact_weight
                FROM user_target_matches
                GROUP BY user2_id
                HAVING SUM(best_weight) > 0
            )
            SELECT
                u.id,
                u.first_name AS firstName,
                u.last_name AS lastName,
                sc.total_weight AS totalWeight,
                ROUND((sc.exact_weight / :pathCount) * 100) AS matchPercentage
            FROM user2 u
                     JOIN user_scores sc ON u.id = sc.user2_id
            ORDER BY matchPercentage DESC, totalWeight DESC, u.last_name ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<UserSkillMatchRecord> findTopMatchingUsers2(String[] targetPaths, int pathCount, int limit);
}
