package com.africinvest.erp.dto.company;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyValidationDto extends CompanyNameDto {

  private boolean validated;

  public CompanyValidationDto() {
    super();
  }

  public CompanyValidationDto(CompanyNameDto companyNameDto) {
    super();
    setId(companyNameDto.getId());
    setName(companyNameDto.getName());
    setStatus(companyNameDto.getStatus());
    setShortName(companyNameDto.getShortName());
    setSector(companyNameDto.getSector());
    setAlias(companyNameDto.getAlias());
  }
}
