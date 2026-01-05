package com.gini.jsonsearch.ltree.blaze.views;

import com.blazebit.persistence.CTE;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@CTE
@Entity
public class UserScoreCTE {

    @Id
    private UUID userId;
    private BigDecimal totalWeight;
//    private BigDecimal matchPercentage;


}
