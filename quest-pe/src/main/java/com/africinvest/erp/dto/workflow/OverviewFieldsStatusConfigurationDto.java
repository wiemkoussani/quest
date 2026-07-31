package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewFieldsStatusConfigurationDto {

  private Long id;

  private boolean mandatory;

  private boolean displayed;

  private StatusDto status;

  private OverviewFieldsDto associatedField;
}
