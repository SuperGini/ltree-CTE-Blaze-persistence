package com.gini.jsonsearch;

import com.gini.jsonsearch.criteria.CriteriaRepository;
import com.gini.jsonsearch.criteria.CriteriaRepository2;
import com.gini.jsonsearch.ltree.blaze.repository.CustomBlazeRepository;
import com.gini.jsonsearch.ltree.blaze.test.BlazeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@RequiredArgsConstructor
public class JsonSearchApplication implements CommandLineRunner {

    private final CriteriaRepository criteriaRepository;
    private final CriteriaRepository2 criteriaRepository2;
    private final BlazeRepository blazeRepository;
    private final CustomBlazeRepository customBlazeRepository;

    static void main(String[] args) {
        SpringApplication.run(JsonSearchApplication.class, args);



    }

    @Override
    public void run(String... args) throws Exception {

//        criteriaRepository.testCriteriaAPI1();
//        criteriaRepository.testCriteriaAPI3();

//        criteriaRepository2.criteriaTest1();
//        criteriaRepository2.criteriaTest2();

        String[] targetPaths = {
                "software.backend.java",
                "cloud.azure.aks",
                "cloud.aws.aws_s3"
        };

//        blazeRepository.test();
//        customBlazeRepository.findUser2Views();
//        customBlazeRepository.findMatchingUsers(2, targetPaths, 20);

    }
}
