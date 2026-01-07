EXPLAIN
WITH user_target_matches AS (SELECT us.user2_id,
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
                                      CROSS JOIN unnest(ARRAY ['software.backend.java', 'cloud.aws.aws_s3']::ltree[]) AS target(path)
                             GROUP BY us.user2_id, target.path),
     user_scores AS (SELECT user2_id,
                            SUM(best_weight) AS total_weight,
                            SUM(is_exact)    AS exact_weight
                     FROM user_target_matches
                     GROUP BY user2_id
                     HAVING SUM(best_weight) > 0),
     user_skill_details AS (
         -- collect objects containing name and level
         SELECT us.user2_id,
                JSONB_AGG(JSONB_BUILD_OBJECT('skillName', s.skill_name, 'skillLevel', us.level)) AS skill_json
         FROM user_skill us
                  JOIN skills2 s ON us.skills2_id = s.id
         WHERE us.user2_id IN (SELECT user2_id FROM user_scores)
         GROUP BY us.user2_id),
     user_address_details AS (
         -- Aggregate addresses into JSON
         SELECT user2_id,
                JSONB_AGG(JSONB_BUILD_OBJECT('street', street, 'number', number)) AS address_json
         FROM address2
         WHERE user2_id IN (SELECT user2_id FROM user_scores)
         GROUP BY user2_id)
SELECT u.id,
       u.first_name                       AS firstName,
       u.last_name                        AS lastName,
       sc.total_weight                    AS totalWeight,
       ROUND((sc.exact_weight / 2) * 100) AS matchPercentage,
       sl.skill_json                      AS userSkills,
       ad.address_json                    AS addresses
FROM user2 u
         JOIN user_scores sc ON u.id = sc.user2_id
         JOIN user_skill_details sl ON u.id = sl.user2_id
         LEFT JOIN user_address_details ad ON u.id = ad.user2_id
ORDER BY matchPercentage DESC, totalWeight DESC, u.last_name ASC
LIMIT 20;

EXPLAIN
select u1_0.id,u1_0.first_name,u1_0.last_name,a1_0.id,a1_0.number,a1_0.street,s1_0.id,s1_0.level,s1_0.skills2_id,s2_0.id,s2_0.path,s2_0.skill_name from user2 u1_0 left join address2 a1_0 on u1_0.id=a1_0.user2_id left join user_skill s1_0 on u1_0.id=s1_0.user2_id left join skills2 s2_0 on s2_0.id=s1_0.skills2_id;

EXPLAIN
select u1_0.id,(select jsonb_agg(jsonb_build_object('f0','' || a1_0.id,'f1','' || a1_0.number,'f2','' || a1_0.street)) from address2 a1_0 where u1_0.id=a1_0.user2_id),u1_0.first_name,u1_0.last_name,(select jsonb_agg(jsonb_build_object('f0','' || s1_0.id,'f1','' || s1_0.level,'f2','' || s2_0.id,'f3','' || s2_0.skill_name)) from user_skill s1_0 left join skills2 s2_0 on s2_0.id=s1_0.skills2_id where u1_0.id=s1_0.user2_id) from user2 u1_0;


SELECT u.first_name, u.last_name, sk.skill_name
FROM user2 u
JOIN user_skill us ON us.user2_id = u.id
JOIN skills2 sk ON us.skills2_id = sk.id
WHERE us.level = 1;

select u1_0.id,(select jsonb_agg(jsonb_build_object('f0','' || a1_0.id,'f1','' || a1_0.number,'f2','' || a1_0.street)) from address2 a1_0 where u1_0.id=a1_0.user2_id),u1_0.first_name,u1_0.last_name,s1_0.id,s1_0.level,s2_0.id,s2_0.skill_name from user2 u1_0 left join user_skill s1_0 on u1_0.id=s1_0.user2_id left join skills2 s2_0 on s2_0.id=s1_0.skills2_id where s1_0.level=1;


-- doStuff3 method query
EXPLAIN
select
    uc1_0.user_id,
    uc1_0.first_name,
    uc1_0.score
from (
         select
             u1_0.id,
             u1_0.first_name,
             ((sum(bmc1_0.max_score)/cast(4.0 as float(53)))*100)
         from (
                  select
                      u1_0.id,
                      tpc1_0.path,
                      max(case
                              when s2_0.path <@ tpc1_0.path::ltree=true then 1.0
                              when nlevel(lca(s2_0.path, tpc1_0.path::ltree))>=2 then 0.4
                              when nlevel(lca(s2_0.path, tpc1_0.path::ltree))=1 then 0.2
                              else 0 end
                      )
                  from user2 u1_0
                           join user_skill s1_0 on u1_0.id=s1_0.user2_id
                           join skills2 s2_0 on s2_0.id=s1_0.skills2_id,
                       (
                           select ve1_0.val
                           from (
                                    select * from (
                                                      VALUES
                                                          (cast('software.backend.java' as varchar)),
                                                          (cast('cloud.azure.aks' as varchar)),
                                                          (cast('cloud.aws.aws_s3' as varchar)),
                                                          (cast('ai.computer_vision.yolo' as varchar))
                                                  ) fltr_nulls_tbl_als_(val)
                                    where fltr_nulls_tbl_als_.val is not null
                                ) ve1_0
                       ) tpc1_0(path)
                  group by u1_0.id,tpc1_0.path
              ) bmc1_0(user_id,target_path,max_score)
                  join user2 u1_0 on (u1_0.id=bmc1_0.user_id)
         group by u1_0.id,u1_0.first_name
         order by ((sum(bmc1_0.max_score)/4.0)*100) desc nulls last
     ) uc1_0(user_id,first_name,score);










