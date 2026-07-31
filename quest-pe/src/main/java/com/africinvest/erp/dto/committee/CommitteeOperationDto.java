package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeOperationDto {

  private boolean active;

  private Integer id;

  private String label;

  private String operation;

  private ParameterDto committeeMeetingType;

  public CommitteeOperationDto() {
  }
}
