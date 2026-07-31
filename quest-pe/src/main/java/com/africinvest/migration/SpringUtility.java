package com.africinvest.migration;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringUtility implements ApplicationContextAware {

  private static ApplicationContext applicationContext;

  public static <T> T getBean(final Class clazz) {
    return (T) applicationContext.getBean(clazz);
  }

  public static ApplicationContext getContext() {
    return applicationContext;
  }

  @Override
  public void setApplicationContext(final ApplicationContext applicationContext) {
    SpringUtility.applicationContext = applicationContext;
  }
}
