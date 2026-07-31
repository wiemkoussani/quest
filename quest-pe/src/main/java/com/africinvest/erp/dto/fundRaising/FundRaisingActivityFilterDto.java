package com.africinvest.erp.dto.fundRaising;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingActivityFilterDto {

  private List<Long> investors;

  private List<Long> funds;

  private Date date;

  public FundRaisingActivityFilterDto() {
    this.investors = new ArrayList<Long>();
    this.funds = new ArrayList<Long>();
  }
}
