package com.africinvest.erp.beans;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class InitializerBean {

  @PostConstruct
  public void init() {
    System.out.println("Bean Initializer");
  }

}
