package com.gini.jsonsearch.ltree.cte.cte;

import com.blazebit.persistence.CTE;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@CTE
@Entity
public class TargetPathCte {

    @Id
    String path;
}
