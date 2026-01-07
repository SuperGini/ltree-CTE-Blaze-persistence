SELECT u.id, u.first_name, u.last_name, sk2.path, sk2.skill_name
FROM user2 u
         JOIN user_skill us ON u.id = us.user2_id
         JOIN skills2 sk2 ON us.skills2_id = sk2.id
WHERE sk2.path <@ 'software.frontend.typescript'
   OR sk2.path <@ 'software.frontend';


SELECT u.id,
       u.first_name,
       u.last_name,
       -- Concatenate all skill names into one string separated by commas
       STRING_AGG(s.skill_name, ', ' ORDER BY s.skill_name) AS skill_list,
       -- Calculate the score for ranking
       SUM(
               CASE
                   WHEN s.path <@ 'software.backend.java' THEN 1.0
                   WHEN s.path <@ 'software.backend.python' THEN 1.0
                   WHEN s.path <@ 'cloud.aws.aws' THEN 1.0
                   -- Partial credit for parent matches (the fallback)
                   WHEN s.path <@ 'software.backend' THEN 0.4
                   WHEN s.path <@ 'cloud.aws' THEN 0.4
                   ELSE 0.01
                   END
       )                                                    as total_score
FROM user2 u
         JOIN user_skill us ON u.id = us.user2_id
         JOIN skills2 s ON us.skills2_id = s.id
GROUP BY u.id, u.first_name, u.last_name
-- Only return users who have at least some match in the relevant domains
HAVING SUM(CASE WHEN s.path <@ 'software' OR s.path <@ 'cloud' THEN 1 ELSE 0 END) > 0
ORDER BY total_score DESC
LIMIT 20;



SELECT u.id,
       u.first_name,
       u.last_name,
       skill_data.all_skills                        AS matching_skills,
       score_data.total_weight, -- Used for tie-breaking in ORDER BY
       -- We use exact_weight for the percentage calculation
       ROUND((score_data.exact_weight / 6.0) * 100) AS match_percentage
FROM user2 u
         JOIN (SELECT inner_score.user2_id,
                      SUM(inner_score.best_weight)   AS total_weight,
                      SUM(inner_score.strict_weight) AS exact_weight
               FROM (SELECT us.user2_id,
                            target.path AS target_path,
                            -- Full weight logic for ranking
                            MAX(CASE
                                    WHEN s.path <@ target.path THEN 1.0
                                    WHEN s.path @> target.path THEN 0.4
                                    WHEN s.path <@ 'software' OR s.path <@ 'cloud' OR s.path <@ 'ai' THEN 0.1
                                    ELSE 0
                                END)    AS best_weight,
                            -- Strict weight logic for percentage
                            MAX(CASE
                                    WHEN s.path <@ target.path THEN 1.0
                                    ELSE 0
                                END)    AS strict_weight
                     FROM user_skill us
                              JOIN skills2 s ON us.skills2_id = s.id
                              CROSS JOIN unnest(ARRAY ['software.backend.java', 'software.backend', 'software', 'cloud.azure.aks', 'cloud.azure', 'cloud']::ltree[]) AS target(path)
                     GROUP BY us.user2_id, target.path) AS inner_score
               GROUP BY inner_score.user2_id) AS score_data ON u.id = score_data.user2_id

         JOIN (SELECT us_list.user2_id,
                      STRING_AGG(DISTINCT s_list.skill_name, ', ') AS all_skills
               FROM user_skill us_list
                        JOIN skills2 s_list ON us_list.skills2_id = s_list.id
               GROUP BY us_list.user2_id) AS skill_data ON u.id = skill_data.user2_id

WHERE score_data.total_weight > 0
-- Order by percentage first, then use the total_weight (with fallbacks) to rank ties
ORDER BY match_percentage DESC, total_weight DESC, u.last_name ASC
LIMIT 20;


--  e cel mai ok in acest moment asta--------////////////////////////////////////////////////////
EXPLAIN
WITH user_target_matches AS (
    -- Step 1: Calculate the best weight per target and identify matching skill names
    SELECT us.user2_id,
           target.path                                              AS target_path,
           MAX(CASE
                   WHEN s.path <@ target.path THEN 1.0
                   WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                   WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                   ELSE 0
               END)                                                 AS best_weight,
           MAX(CASE WHEN s.path <@ target.path THEN 1.0 ELSE 0 END) AS is_exact
    FROM user_skill us
             JOIN skills2 s ON us.skills2_id = s.id
             CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
    GROUP BY us.user2_id, target.path),
     user_scores AS (
         -- Step 2: Sum the weights per user
         SELECT user2_id,
                SUM(best_weight) AS total_weight,
                SUM(is_exact)    AS exact_weight
         FROM user_target_matches
         GROUP BY user2_id
         HAVING SUM(best_weight) > 0),
     user_skill_list AS (
         -- Step 3: Get the skill names separately (only for those who qualified)
         -- This is much faster because we only aggregate for matching users
         SELECT us.user2_id,
                STRING_AGG(DISTINCT s.skill_name, ', ') AS all_skills
         FROM user_skill us
                  JOIN skills2 s ON us.skills2_id = s.id
         WHERE us.user2_id IN (SELECT user2_id FROM user_scores)
         GROUP BY us.user2_id)
SELECT u.id,
       u.first_name,
       u.last_name,
       sl.all_skills,
       sc.total_weight,
       ROUND((sc.exact_weight / 4.0) * 100) AS match_percentage
FROM user2 u
         JOIN user_scores sc ON u.id = sc.user2_id
         JOIN user_skill_list sl ON u.id = sl.user2_id
ORDER BY match_percentage DESC, total_weight DESC, u.last_name ASC
LIMIT 20;


ANALYZE skills2;



-- total_weight with skill level
-- de transformat cloud in cloud.aws, cloud.aws_s3, cloud.azure, cloud.azure_function etc.
EXPLAIN
SELECT u.id,
       u.first_name,
       u.last_name,
       skill_data.all_skills                        AS matching_skills,
       score_data.total_weight,
       -- match_percentage remains strict (1.0 per exact match / 3 targets)
       ROUND((score_data.exact_weight / 4.0) * 100) AS match_percentage
FROM user2 u
         JOIN (SELECT inner_score.user2_id,
                      SUM(inner_score.best_weight)   AS total_weight,
                      SUM(inner_score.strict_weight) AS exact_weight
               FROM (SELECT us.user2_id,
                            target.path AS target_path,
                            -- RANKING WEIGHT: Includes Base Match + (Level * 0.1)
                            MAX(CASE
                                -- Exact match gets 1.0 + level bonus (e.g., Level 5 = 1.5)
                                    WHEN s.path <@ target.path THEN 1.0 + (us.level * 0.1)
                                -- Fallback matches get lower base + level bonus (e.g., Level 5 = 0.9)
                                    WHEN s.path @> target.path THEN 0.4 + (us.level * 0.1)
                                -- Domain matches get small base + level bonus (e.g., Level 5 = 0.6)
                                    WHEN s.path <@ 'software' OR s.path <@ 'cloud' OR s.path <@ 'ai'
                                        THEN 0.1 + (us.level * 0.1)
                                    ELSE 0
                                END)    AS best_weight,
                            -- PERCENTAGE WEIGHT: Remains strict 1.0/0.0
                            MAX(CASE
                                    WHEN s.path <@ target.path THEN 1.0
                                    ELSE 0
                                END)    AS strict_weight
                     FROM user_skill us
                              JOIN skills2 s ON us.skills2_id = s.id
                              CROSS JOIN unnest(ARRAY ['software.backend.java', 'software.backend.python', 'cloud.aws.aws_s3']::ltree[]) AS target(path)
                     GROUP BY us.user2_id, target.path) AS inner_score
               GROUP BY inner_score.user2_id) AS score_data ON u.id = score_data.user2_id

         JOIN (SELECT us_list.user2_id,
                      STRING_AGG(DISTINCT s_list.skill_name || ' (Lvl ' || us_list.level || ')', ', ') AS all_skills
               FROM user_skill us_list
                        JOIN skills2 s_list ON us_list.skills2_id = s_list.id
               GROUP BY us_list.user2_id) AS skill_data ON u.id = skill_data.user2_id

WHERE score_data.total_weight > 0
ORDER BY match_percentage DESC, total_weight DESC, u.last_name ASC
LIMIT 20;


SELECT us.user2_id,
       target.path                                              AS target_path,
       MAX(CASE
               WHEN s.path <@ target.path THEN 1.0
               WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
               WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
               ELSE 0
           END)                                                 AS best_weight,
       MAX(CASE WHEN s.path <@ target.path THEN 1.0 ELSE 0 END) AS is_exact
FROM user_skill us
         JOIN skills2 s ON us.skills2_id = s.id
         CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
GROUP BY us.user2_id, target.path;

SELECT
    results.user2_id,
    SUM(results.best_weight) AS total_score,
    COUNT(*) FILTER (WHERE results.best_weight = 1.0) AS exact_matches
FROM (
         -- Your original query starts here
         SELECT us.user2_id,
                target.path,
                MAX(CASE
                        WHEN s.path <@ target.path THEN 1.0
                        WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                        WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                        ELSE 0
                    END) AS best_weight
         FROM user_skill us
                  JOIN skills2 s ON us.skills2_id = s.id
                  CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
         GROUP BY us.user2_id, target.path
         -- Your original query ends here
     ) AS results
GROUP BY results.user2_id
ORDER BY total_score DESC;

SELECT
    results.user2_id,
    SUM(results.best_weight) AS total_score
FROM (
         -- Your original query starts here
         SELECT us.user2_id,
                target.path,
                MAX(CASE
                        WHEN s.path <@ target.path THEN 1.0
                        WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                        WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                        ELSE 0
                    END) AS best_weight
         FROM user_skill us
                  JOIN skills2 s ON us.skills2_id = s.id
                  CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
         GROUP BY us.user2_id, target.path
         -- Your original query ends here
     ) AS results
GROUP BY results.user2_id
ORDER BY total_score DESC;


SELECT
    results.user2_id,
    SUM(results.best_weight) AS total_score
FROM (
         -- Your original query starts here
         SELECT userSkills.user2_id,
                target.path,
                MAX(CASE
                        WHEN s.path <@ target.path THEN 1.0
                        WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                        WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                        ELSE 0
                    END) AS best_weight
         FROM user_skill userSkills
                  JOIN skills2 s ON userSkills.skills2_id = s.id
                  CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
         GROUP BY userSkills.user2_id, target.path
         -- Your original query ends here
     ) AS results
GROUP BY results.user2_id
ORDER BY total_score DESC;






WITH user_skill_weights AS (
    -- Step 1: Calculate the best weight per user per target skill
    SELECT
        us.user2_id,
        target.path AS target_path,
        MAX(CASE
                WHEN s.path <@ target.path THEN 1.0
                WHEN nlevel(lca(s.path, target.path)) >= 2 THEN 0.4
                WHEN nlevel(lca(s.path, target.path)) = 1 THEN 0.2
                ELSE 0
            END) AS best_weight
    FROM user_skill us
             JOIN skills2 s ON us.skills2_id = s.id
             CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.azure.aks', 'cloud.aws.aws_s3', 'ai.computer_vision.yolo']::ltree[]) AS target(path)
    GROUP BY us.user2_id, target.path
)
-- Step 2: Aggregate the weights to get the final score per user
SELECT
    user2_id,
    SUM(best_weight) AS total_score
FROM user_skill_weights
GROUP BY user2_id
ORDER BY total_score DESC;