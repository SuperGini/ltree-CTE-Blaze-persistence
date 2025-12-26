package com.gini.jsonsearch.ltree.persistence.repository;

import com.gini.jsonsearch.ltree.persistence.entites.Skills2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface Skills2Repository extends JpaRepository<Skills2, UUID> {

    @Query("""
            SELECT s.path FROM Skills2 s WHERE s.skillName IN :skills
            """)
    List<String> findPaths(List<String> skills);


}
