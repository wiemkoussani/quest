package com.africinvest.app;

import com.africinvest.erp.repository.base.GenericDeleteRepositoryImpl;
import com.blazebit.persistence.integration.view.spring.EnableEntityViews;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;
import org.springframework.data.envers.repository.support.EnversRevisionRepositoryFactoryBean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@EnableWebSecurity
@EnableJpaAuditing
@Configuration
//@ImportResource("classpath:WEB-INF/spring/erpContext-servlet.xml")
@EntityScan({"com.africinvest.erp.domain", "com.africinvest.integration.affinity"})
@PropertySources({
    @PropertySource("file:///var/africinvest_config/application.properties"),
    @PropertySource("file:///var/africinvest_config/database.properties"),
    @PropertySource("file:///var/africinvest_config/smtp.properties"),
    @PropertySource("file:///var/africinvest_config/affinity.properties")
})
@EnableJpaRepositories(value = {"com.africinvest.erp.repository",
    "com.africinvest.integration.affinity"},
    repositoryFactoryBeanClass = EnversRevisionRepositoryFactoryBean.class, repositoryBaseClass = GenericDeleteRepositoryImpl.class)
@ComponentScan("com.africinvest")
@EnableEntityViews("com.africinvest.erp.views")
public class AppConfig {

}
