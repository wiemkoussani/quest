package com.africinvest.erp.config.BlazePersistenceConfiguration;


import com.africinvest.utils.annotations.RuleEntity;
import com.blazebit.persistence.Criteria;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViews;
import com.blazebit.persistence.view.spi.EntityViewConfiguration;
import java.util.List;
import jakarta.persistence.EntityManagerFactory;
import org.reflections.Reflections;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.reflections.util.FilterBuilder;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;


@Configuration
@EnableAutoConfiguration
public class BlazePersistenceConfiguration {

  public static List<Class<?>> entityViewClasses;


  @Bean
  public EntityViewConfiguration entityViewConfiguration() {
    EntityViewConfiguration config = EntityViews.createDefaultConfiguration();

    Reflections reflections = new Reflections(new ConfigurationBuilder()
        .setUrls(ClasspathHelper.forClassLoader())
        .filterInputsBy(new FilterBuilder().include(".*com\\.africinvest\\.erp\\.views.*"))
    );

    entityViewClasses = reflections
        .getTypesAnnotatedWith(EntityView.class, true)
        .stream()
        .toList();

    for (Class<?> entityViewClass : entityViewClasses) {
      config.addEntityView(entityViewClass);
    }

    return config;
  }

  @Bean
  @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
  @Lazy(false)
  public EntityViewManager createEntityViewManager(CriteriaBuilderFactory cbf, EntityViewConfiguration entityViewConfiguration) {
    return entityViewConfiguration.createEntityViewManager(cbf);
  }

  @Bean
  public CriteriaBuilderFactory createCriteriaBuilderFactory(EntityManagerFactory entityManagerFactory) {
    return Criteria.getDefault().createCriteriaBuilderFactory(entityManagerFactory);
  }
}


