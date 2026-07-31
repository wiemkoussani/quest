package com.africinvest.erp.dto.accessRights;

import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class SharingRuleDto {

  private Long id;

  private String name;
  private String description;

  private Set<AIUserDto> userSet;

  private Set<AfricinvestEntityDto> entitySet;

  private Set<DealNameDto> dealSet;

  private PrivilegeDto privilege;

  private ComplianceRuleDto userRule;

  private ComplianceRuleDto entityRule;

  private ModuleDto module;

}

