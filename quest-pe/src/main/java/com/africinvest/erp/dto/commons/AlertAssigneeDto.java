package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AlertAssigneeDto {

  private Long id;

  private AfricinvestEntityDto assignee;

  private DealNameDto deal;

  private String name;

  private AssigneeTypeEnum type;

  public AlertAssigneeDto(AfricinvestEntityDto assignee, String name, AssigneeTypeEnum type) {
    this.assignee = assignee;
    this.name = name;
    this.type = type;
  }

  public AlertAssigneeDto(DealNameDto deal, String name, AssigneeTypeEnum type) {
    this.deal = deal;
    this.name = name;
    this.type = type;
  }
}
