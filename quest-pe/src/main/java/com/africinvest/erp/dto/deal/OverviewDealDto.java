package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.company.CompanyOverviewDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewDealDto {

  private CompanyOverviewDto company;

  private DealOverviewDto deal;

  public OverviewDealDto() {
    company = new CompanyOverviewDto();
    deal = new DealOverviewDto();
  }
}
