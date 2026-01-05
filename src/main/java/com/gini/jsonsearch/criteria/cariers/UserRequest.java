package com.gini.jsonsearch.criteria.cariers;

import com.gini.jsonsearch.ltree.persistence.enums.Level;

public record UserRequest(
        String address,
        String skills,
        Level level


) {
}
