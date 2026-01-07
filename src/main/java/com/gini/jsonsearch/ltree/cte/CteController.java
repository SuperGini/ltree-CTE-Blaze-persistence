package com.gini.jsonsearch.ltree.cte;

import com.gini.jsonsearch.ltree.cte.cte.CteRepository;
import com.gini.jsonsearch.ltree.cte.cte.UserCte;
import com.gini.jsonsearch.ltree.cte.viewsAndCte.BlazeViewsAndCteRepository;
import com.gini.jsonsearch.ltree.cte.viewsAndCte.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CteController {

    private final CteRepository cteRepository;
    private final BlazeViewsAndCteRepository blazeViewsAndCteRepository;

    @GetMapping("/cte")
    public void get(){
        cteRepository.doStuff();
    }

    @GetMapping("/cte2")
    public void get2(){
        cteRepository.doStuff2();
    }

    @GetMapping("/cte3")
    public void get3(){
        cteRepository.doStuff3();
    }

    @GetMapping("/cte4")
    public List<UserCte> get4(@RequestBody CteRepository.UserSearchCriteria criteria){
       return cteRepository.doStuff4(criteria);
    }

    @GetMapping("/cte5")
    public List<UserDto> get5(@RequestBody CteRepository.UserSearchCriteria criteria){
        return blazeViewsAndCteRepository.doStuff(criteria);

    }
}
