package com.africinvest.erp.dto.company;

import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyShortNameDto {

  private Long id;

  private String name;

  private String shortName;

  private CompanyDynamicStatusEnum dynamicCompanyStatus;

  public CompanyShortNameDto() {
  }

  public CompanyShortNameDto(Long id, String name, String shortName, CompanyDynamicStatusEnum dynamicCompanyStatus) {
    this.id = id;
    this.name = name;
    this.shortName = shortName;
    this.dynamicCompanyStatus = dynamicCompanyStatus;
  }
}
