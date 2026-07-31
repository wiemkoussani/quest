package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.company.CompanyFieldsValidationDto;
import com.africinvest.erp.dto.deal.DealFieldsValidationDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangingStatusFieldsDto {

  private CompanyFieldsValidationDto company;

  private DealFieldsValidationDto deal;
}
