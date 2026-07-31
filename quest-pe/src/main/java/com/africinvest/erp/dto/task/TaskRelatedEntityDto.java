package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRelatedEntityDto {

  private String name;

  private AfricinvestEntityEnumType type;

  private GrantStatusEnum grantStatus;

  public TaskRelatedEntityDto() {
  }

  public TaskRelatedEntityDto(AfricinvestEntityDto africinvestEntityDto) {
    this.name = africinvestEntityDto.getName();
    this.type = africinvestEntityDto.getType();
  }
  public TaskRelatedEntityDto(String name ,AfricinvestEntityEnumType type ) {
    this.name = name;
    this.type = type;
  }

  public TaskRelatedEntityDto(String dealShortName) {
    this.name = dealShortName;
    this.type = AfricinvestEntityEnumType.DEAL;
  }

  public TaskRelatedEntityDto( String benefitGrantDecisionNumber, GrantStatusEnum grantStatus) {
    this.name = benefitGrantDecisionNumber;
    this.grantStatus = grantStatus;
  }
}
