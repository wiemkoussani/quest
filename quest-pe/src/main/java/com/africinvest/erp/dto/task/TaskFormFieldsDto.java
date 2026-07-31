package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskFormFieldsDto {

  private boolean isSkiped;
  private DealDetailsDto dealDetails;
  private CompanyDetailsDto companyDetails;
}
