package com.gini.jsonsearch.ltree.cte.viewsAndCte;

import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import com.gini.jsonsearch.ltree.cte.cte.CteRepository;
import com.gini.jsonsearch.ltree.persistence.entites.User2;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.lang.IO.println;

@Repository
@RequiredArgsConstructor
public class BlazeViewsAndCteRepository {

    private final EntityViewManager entityViewManager;
    private final EntityManager entityManager;
    private final CriteriaBuilderFactory criteriaBuilderFactory;

    @Transactional
    public List<UserDto> doStuff(CteRepository.UserSearchCriteria criteria) {

//       var x =  entityViewManager.find(em, UserDto.class, UUID.fromString("019b3dbe-8915-76fe-826b-4a98fdaf17dc"));

        CriteriaBuilder<User2> cb = criteriaBuilderFactory.create(entityManager, User2.class);
        EntityViewSetting<UserDto, CriteriaBuilder<UserDto>> setting =
                EntityViewSetting.create(UserDto.class );

        setting.addOptionalParameter("criteria", criteria);

        var y = entityViewManager.applySetting(setting, cb)
                .getResultList();

//       println(x);

//       return x;

        return y;

    }
}
