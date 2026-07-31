package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewFieldsConfigPerStatusDto {

  private String label;

  private OverviewFieldsStatusConfigurationDto fieldConfiguration;

  public OverviewFieldsConfigPerStatusDto() {
  }
}
