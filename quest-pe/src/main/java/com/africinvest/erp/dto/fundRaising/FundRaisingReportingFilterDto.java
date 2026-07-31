package com.africinvest.erp.dto.fundRaising;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingReportingFilterDto {

  private List<Long> funds;

  private List<Long> investors;

  public FundRaisingReportingFilterDto() {
    this.funds = new ArrayList<Long>();
    this.investors = new ArrayList<Long>();
  }

}
