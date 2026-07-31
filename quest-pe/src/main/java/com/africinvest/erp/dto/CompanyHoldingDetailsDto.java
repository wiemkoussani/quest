package com.africinvest.erp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyHoldingDetailsDto {

  private Boolean holdingCompany;
  private Boolean subsidiaryOfHoldingCompany;
  private String holdingCompanyLicenceType;
}
