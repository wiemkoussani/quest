package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.enumerations.CommitteeMembershipTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeMembershipDto {

  private Long endDate;

  private Long id;

  private Boolean independant;

  private AfricinvestEntityDto name;

  private AfricinvestEntityDto representing;

  private AfricinvestEntityDto nameShortcut;

  private AfricinvestEntityDto representingShortcut;

  private Long startDate;

  private Boolean himself;

  private CommitteeMembershipTypeEnum type;

  private ParameterDto committeeMemberType;

  private CommitteeMemberDto committeeMember;

  private SubmittedFormDto submittedForm;
}
