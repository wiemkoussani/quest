package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.enumerations.DealStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusDto {

  private Long id;

  private String label;

  private Integer rank;

  private StatusDto originalStatus;

  private String color;

  private DealStatusEnum relatedConcreteStatus;

  private boolean deletable;


  public StatusDto() {
  }
}
