package com.gini.jsonsearch.criteria;

import com.gini.jsonsearch.ltree.persistence.entites.User2;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import static java.lang.IO.println;

@Repository
@RequiredArgsConstructor
public class CriteriaRepository {

    private final EntityManager em;

    public void testCriteriaAPI1() {


        var builder = em.getCriteriaBuilder();                             //1.create criteria builder
        var criteriaQuery = builder.createQuery(User2.class);       //2. what we return at the end
        var userRoot = criteriaQuery.from(User2.class);                   //3. Where we start the query  -> what is the root -> MUST be an entity always

//        criteriaQuery.select(userRoot);  // SELECT u FROM User2 u
        criteriaQuery.select(userRoot.get("firstName"));  // SELECT u.firstName FROM User2 u

        var query = em.createQuery(criteriaQuery);     // give the query to the entity manager


        query.getResultList()
                .forEach(user2 -> {
                    println(user2.getFirstName() + " " + user2.getLastName());
                });


    }

    public void testCriteriaAPI2() {
        var builder = em.getCriteriaBuilder();                             //1.create criteria builder
        var criteriaQuery = builder.createQuery(String.class);       //2. what we return at the end
        var userRoot = criteriaQuery.from(User2.class);                   //3. Where we start the query  -> what is the root

        criteriaQuery.select(userRoot.get("firstName"));            // SELECT u.firstName FROM User2 u

        var query = em.createQuery(criteriaQuery);     // give the query to the entity manager

        query.getResultList()
                .forEach(user2 -> {
                    println(user2);
                });

    }

    //multiselect
    public void testCriteriaAPI3() {

        var builder = em.getCriteriaBuilder();
        var criteriaQuery = builder.createQuery(Object[].class);
        var userRoot = criteriaQuery.from(User2.class); //creates a new root every time we call the from method


        criteriaQuery
                .multiselect(userRoot.get("firstName"), userRoot.get("lastName"))
                .where(builder.ge(userRoot.get("firstName"), userRoot.get("lastName")))
                .groupBy(userRoot.get("firstName"))
                .orderBy(builder.desc(userRoot.get("firstName")));

        var query = em.createQuery(criteriaQuery);

        query.getResultList()
                .forEach(user2 -> println(user2[0] + " " + user2[1]));


    }


}
