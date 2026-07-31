package com.africinvest.erp.beans;

import com.africinvest.utils.EntityDeleteJointsCheckConfiguration;
import com.africinvest.utils.EntityJointConfiguration;
import java.util.HashMap;
import java.util.List;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EntityDeleteJointsConfigInitiBean {

  private final EntityDeleteJointsCheckConfiguration entityDeleteJointsCheckConfiguration;
  @Getter
  private HashMap<Class<?>, List<EntityJointConfiguration>> jointsConfigurationByClass = new HashMap<Class<?>, List<EntityJointConfiguration>>();

  @PostConstruct
  public void setJointsConfigurationByClass() {
    this.jointsConfigurationByClass = entityDeleteJointsCheckConfiguration.getJointsConfigurationByClass();
  }
}
