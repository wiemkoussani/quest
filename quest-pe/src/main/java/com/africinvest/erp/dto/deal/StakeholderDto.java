package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StakeholderDto {

  private Long id;

  private AfricinvestEntityDto stakeholderInfo;

  private ParameterDto role;

  private SubmittedFormDto submittedForm;
}
