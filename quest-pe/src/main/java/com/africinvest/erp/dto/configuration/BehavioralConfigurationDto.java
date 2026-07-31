package com.africinvest.erp.dto.configuration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Deprecated
public class BehavioralConfigurationDto {

  private Long id;

  private boolean enableTwoFA;

  public BehavioralConfigurationDto() {

  }
}
