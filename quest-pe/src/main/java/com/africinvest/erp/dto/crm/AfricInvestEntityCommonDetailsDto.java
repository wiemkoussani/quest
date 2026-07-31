package com.africinvest.erp.dto.crm;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AfricInvestEntityCommonDetailsDto {

  private Long id;

  private String name;

  private String shortName;

  private AfricinvestEntityEnumType type;

  private CompanyDynamicStatusEnum dynamicCompanyStatus;
}
