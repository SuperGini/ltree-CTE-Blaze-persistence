package com.gini.jsonsearch.ltree.cte.cte;

import com.blazebit.persistence.CTE;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@ToString
@Getter
@Setter
@CTE
@Entity
public class BestMatchCte {

    @Id
    UUID userId;
    String targetPath;
    Double maxScore;
}
