package com.africinvest.app;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.service.impl.document.DocumentServiceImpl;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.DispatcherServlet;


@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableConfigurationProperties(AiClientProperties.class)
public class Application extends SpringBootServletInitializer {

  private static Logger log = LoggerFactory.getLogger(Application.class);

  public static void main(String[] args) throws Exception {
    SecurityContextHolder.setStrategyName(
            SecurityContextHolder.MODE_INHERITABLETHREADLOCAL
    );
    SpringApplication app = new SpringApplication(Application.class);
    app.addInitializers(new DatabaseMigrationValidator());
    app.run(args);
  }


  @Bean
  public ServletRegistrationBean<DispatcherServlet> dispatcherRegistration(DispatcherServlet dispatcherServlet) {
    ServletRegistrationBean<DispatcherServlet> registration = new ServletRegistrationBean<>(dispatcherServlet);
    registration.addUrlMappings(
        "/*",
        "/error",
        "/portals/*",
        "/rest/*",
        "/v2/*",
        "/company-portal/*",
        "/documentation/*"
    );
    registration.setName("dispatcherRegistration");
    registration.setLoadOnStartup(1);
    return registration;
  }

  @Bean
  public org.springframework.boot.autoconfigure.web.servlet.DispatcherServletPath dispatcherServletPath() {
    return () -> "";
  }

  @Bean(name = DispatcherServletAutoConfiguration.DEFAULT_DISPATCHER_SERVLET_REGISTRATION_BEAN_NAME)
  public ServletRegistrationBean<DispatcherServlet> dispatcherServletRegistration(DispatcherServlet dispatcherServlet) {
    ServletRegistrationBean<DispatcherServlet> registration = new ServletRegistrationBean<>(dispatcherServlet);
    registration.setEnabled(false);
    return registration;
  }

  @PostConstruct
  private void init() {
    log.info("creating an executable jar/war with spring boot without parent pom");
  }

}