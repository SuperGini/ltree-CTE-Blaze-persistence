package com.gini.jsonsearch.ltree.blaze.test;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.JoinType;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static java.lang.IO.println;

@Repository
@RequiredArgsConstructor
public class BlazeRepository {

    private final CriteriaBuilderFactory cbf;
    private final EntityManager em;


    public List<User2> test() {
        var cb = cbf.create(em, User2.class)
                .from(User2.class)
                .fetch("addresses");



       var x = cb.getQuery().getResultList();
        println(x);

        return x;
    }






}
