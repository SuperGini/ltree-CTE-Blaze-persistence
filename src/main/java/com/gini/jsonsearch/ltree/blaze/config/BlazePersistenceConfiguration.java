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
@EnableEntityViews("com.gini.jsonsearch.ltree.blaze.views")
public class BlazePersistenceConfiguration {

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public CriteriaBuilderFactory createCriteriaBuilderFactory() {
        CriteriaBuilderConfiguration config = Criteria.getDefault();
        // do some configuration
// 1. Wrap "score_ltree" in a JpqlFunctionGroup
//        config.registerFunction(new JpqlFunctionGroup("score_ltree", new JpqlFunction() {
//            @Override
//            public boolean hasArguments() { return true; }
//
//            @Override
//            public boolean hasParenthesesIfNoArguments() { return true; }
//
//            @Override
//            public Class<?> getReturnType(Class<?> firstArgumentType) {
//                return Double.class; // Important for Hibernate 7
//            }
//
//            @Override
//            public void render(FunctionRenderContext context) {
//                context.addChunk("CASE WHEN ");
//                context.addArgument(0); // This is us.skills2.path (ltree)
//                context.addChunk(" <@ ");
//                context.addArgument(1); // This is the search array (ltree[])
//                context.addChunk(" THEN 1.0 ");
//
//                // CHANGE HERE: combine the single path into the array using array_append
//                context.addChunk("WHEN nlevel(lca_any(array_append(");
//                context.addArgument(1); // The array
//                context.addChunk(", ");
//                context.addArgument(0); // The single path
//                context.addChunk("))) >= 2 THEN 0.4 ");
//
//                context.addChunk("WHEN nlevel(lca_any(array_append(");
//                context.addArgument(1);
//                context.addChunk(", ");
//                context.addArgument(0);
//                context.addChunk("))) = 1 THEN 0.2 ELSE 0.0 END");}
//        }));
//
//        // 2. Wrap "cast_ltree_array" in a JpqlFunctionGroup
//        config.registerFunction(new JpqlFunctionGroup("cast_ltree_array", new JpqlFunction() {
//            @Override
//            public boolean hasArguments() { return true; }
//
//            @Override
//            public boolean hasParenthesesIfNoArguments() {
//                return true;
//            }
//
//            @Override
//            public Class<?> getReturnType(Class<?> firstArgumentType) {
//                return String[].class;
//            }
//
//            @Override
//            public void render(FunctionRenderContext context) {
//                context.addChunk("string_to_array(");
//                context.addArgument(0);
//                context.addChunk(", ',')::ltree[]");
//            }
//        }));
//        config.setProperty("com.blazebit.persistence.parameter_rebind_allowed", "true");
        return config.createCriteriaBuilderFactory(entityManagerFactory);
    }

    @Bean
    public EntityViewManager createEntityViewManager(CriteriaBuilderFactory cbf, EntityViewConfiguration entityViewConfiguration) {
        return entityViewConfiguration
                .registerBasicUserType(Level.class, new LevelViewTypeConverter())
                .createEntityViewManager(cbf);
    }
}
