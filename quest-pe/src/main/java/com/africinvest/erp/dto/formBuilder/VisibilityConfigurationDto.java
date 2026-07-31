package com.africinvest.erp.dto.formBuilder;

import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VisibilityConfigurationDto {

  private Long id;

  private Boolean visibility;

  private ComplianceRuleDto visibilityRule;
  private Boolean dynamicField;

}
