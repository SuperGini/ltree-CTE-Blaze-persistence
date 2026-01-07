package com.gini.jsonsearch.ltree.blaze.config;

import com.blazebit.persistence.Criteria;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.integration.view.spring.EnableEntityViews;
import com.blazebit.persistence.spi.CriteriaBuilderConfiguration;
import com.blazebit.persistence.spi.FunctionRenderContext;
import com.blazebit.persistence.spi.JpqlFunction;
import com.blazebit.persistence.spi.JpqlFunctionGroup;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.spi.EntityViewConfiguration;
import com.gini.jsonsearch.ltree.blaze.views.converter.LevelViewTypeConverter;
import com.gini.jsonsearch.ltree.persistence.enums.Level;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableEntityViews({"com.gini.jsonsearch.ltree.blaze.views", "com.gini.jsonsearch.ltree.cte.viewsAndCte"})
public class BlazePersistenceConfiguration {

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public CriteriaBuilderFactory createCriteriaBuilderFactory() {
        CriteriaBuilderConfiguration config = Criteria.getDefault();

        JpqlFunction isAncestorFn = new JpqlFunction() {
            @Override
            public boolean hasArguments() {
                return false;
            }

            @Override
            public boolean hasParenthesesIfNoArguments() {
                return false;
            }

            @Override
            public Class<?> getReturnType(Class<?> firstArgumentType) {
                return null;
            }

            @Override
            public void render(FunctionRenderContext context) {
                context.addArgument(0);
                context.addChunk(" <@ ");
                context.addArgument(1);
                context.addChunk("::ltree");
            }
        };
        // Register it: First arg is the name, second is whether it's an aggregate (false),
        // third is the function implementation
        config.registerFunction(new JpqlFunctionGroup("ltree_isancestor", isAncestorFn));

        // 2. Create the LCA Function Group
        JpqlFunction lcaFn = new JpqlFunction() {
            @Override
            public boolean hasArguments() {
                return false;
            }

            @Override
            public boolean hasParenthesesIfNoArguments() {
                return false;
            }

            @Override
            public Class<?> getReturnType(Class<?> firstArgumentType) {
                return null;
            }

            @Override
            public void render(FunctionRenderContext context) {
                context.addChunk("lca(");
                context.addArgument(0);
                context.addChunk(", ");
                context.addArgument(1);
                context.addChunk("::ltree)");
            }
        };
        config.registerFunction(new JpqlFunctionGroup("ltree_lca", lcaFn));


        return config.createCriteriaBuilderFactory(entityManagerFactory);
    }

    @Bean
    public EntityViewManager createEntityViewManager(CriteriaBuilderFactory cbf, EntityViewConfiguration entityViewConfiguration) {
        return entityViewConfiguration
                .registerBasicUserType(Level.class, new LevelViewTypeConverter())
                .createEntityViewManager(cbf);
    }
}
