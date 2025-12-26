package com.gini.jsonsearch.criteria;

import com.gini.jsonsearch.ltree.persistence.entites.Address2;
import com.gini.jsonsearch.ltree.persistence.entites.Skills2;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import com.gini.jsonsearch.ltree.persistence.entites.UserSkill;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static java.lang.IO.println;

@Repository
@RequiredArgsConstructor
public class CriteriaRepository2 {

    private final EntityManager em;

    @Transactional
    public void criteriaTest1() {

        var builder = em.getCriteriaBuilder(); //create builder
        var criteriaQuery = builder.createTupleQuery(); //create the return response of the query

        var root = criteriaQuery.from(User2.class);  //SELECT u FROM User2 u

        Join<User2, Address2> addressJoin = root.join("addresses", JoinType.LEFT);
        Join<User2, UserSkill> userSkillJoin = root.join("skills", JoinType.LEFT);
        Join<UserSkill, Skills2> skillJoin = userSkillJoin.join("skills2", JoinType.LEFT);

        criteriaQuery.multiselect(root, addressJoin, userSkillJoin, skillJoin); // SELECT u, a FROM User2 u LEFT JOIN Address2 a




        var q = em.createQuery(criteriaQuery);

        q.getResultStream().forEach(x -> println(x.get(0) + " " + x.get(1)));

        System.out.println("xxx");
    }

    @Transactional //subqueries
    public void criteriaTest2() {
        var builder  =  em.getCriteriaBuilder();
        var mainQuery = builder.createQuery(User2.class); //what we return

        var root = mainQuery.from(User2.class); //where we start the query


        Subquery<Long> subquery = mainQuery.subquery(Long.class);

        Root<User2> subRoot =  subquery.correlate(root); //pentru a face legatura intre variabila User2 u din queriul principal si -> u din subquery. Astfel incat hibernate sa stie ca ne referim la acelasi obiect


        Join<User2, Address2> addressJoin = subRoot.join("addresses", JoinType.INNER);

        subquery.select(builder.count(addressJoin));

        mainQuery.select(root)
                .where(builder.greaterThan(subquery, 1L));

       var result =  em.createQuery(mainQuery).getResultList();

       println(result);

    }

}
