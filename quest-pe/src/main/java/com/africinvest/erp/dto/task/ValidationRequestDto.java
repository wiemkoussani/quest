package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.checklist.CheckListNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.DealStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationRequestDto {

  private AIUserDto applicant;

  private DealStatusEnum currentStatus;

  private CheckListNameDto checkList;

  private String dealName;

  private Long date;

  private Long id;

  private DealStatusEnum requestedStatus;

  private Boolean archived;

  private AIUserDto validator;

  private Boolean validated;

}
