package com.africinvest.erp.beans;

import java.util.Properties;
import org.apache.velocity.spring.VelocityEngineFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class VelocityEngineBean {

  @Bean
  public VelocityEngineFactoryBean velocityEngineFactoryBean() {
    VelocityEngineFactoryBean velocityEngineFactoryBean = new VelocityEngineFactoryBean();
    final Properties properties = new Properties();
    properties.put("resource.loader", "class");
    properties.put("class.resource.loader.class",
        "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
    velocityEngineFactoryBean.setVelocityProperties(properties);
    //VelocityEngine velocityEngine = velocityEngineFactoryBean.getObject();
    return velocityEngineFactoryBean;
  }
}
