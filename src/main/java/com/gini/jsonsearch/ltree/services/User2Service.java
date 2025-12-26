package com.gini.jsonsearch.ltree.services;

import com.gini.jsonsearch.ltree.persistence.projection.UserSkillMatchProjection;
import com.gini.jsonsearch.ltree.persistence.projection.UserSkillMatchRecord;
import com.gini.jsonsearch.ltree.persistence.repository.Skills2Repository;
import com.gini.jsonsearch.ltree.persistence.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class User2Service {

    private final Skills2Repository skills2Repository;
    private final UserRepository userRepository;

    public List<UserSkillMatchRecord> findUserSkillMatchProjectionById(List<String> skills) {

        var skillsPath = skills2Repository.findPaths(skills).toArray(new String[0]);
        var skillsPathCount = skillsPath.length;

        var matchedUsers = userRepository.findTopMatchingUsers(skillsPath, skillsPathCount, 15);

        return matchedUsers;

    }


}
