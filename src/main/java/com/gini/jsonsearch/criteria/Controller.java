package com.gini.jsonsearch.criteria;

import com.gini.jsonsearch.criteria.cariers.UserRequest;
import com.gini.jsonsearch.ltree.blaze.repository.CustomBlazeRepository;
import com.gini.jsonsearch.ltree.blaze.views.User2View;
import com.gini.jsonsearch.ltree.blaze.views.UserView;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class Controller {


    private final CustomBlazeRepository customBlazeRepository;

    @GetMapping("/user-view")
    public List<UserView> showUserView(@RequestBody UserRequest userRequest) {

        var x = customBlazeRepository.findUserViews3(userRequest);
        return x;
    }


}
