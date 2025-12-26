package com.gini.jsonsearch.ltree.controllers;

import com.gini.jsonsearch.ltree.persistence.projection.UserSkillMatchProjection;
import com.gini.jsonsearch.ltree.persistence.projection.UserSkillMatchRecord;
import com.gini.jsonsearch.ltree.services.User2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class User2Controller {

    private final User2Service user2Service;

    @GetMapping("/match")
    public List<UserSkillMatchRecord> findTopMatchingUsers(@RequestBody List<String> targetPaths) {
        return user2Service.findUserSkillMatchProjectionById(targetPaths);

    }
}
