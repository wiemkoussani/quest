package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactDataIndicatorDto {

  protected Long id;
  private CompanyNameDto company;
  private ParameterDto financialSector;
  private String name;
}
