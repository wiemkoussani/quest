package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OtherFundDto {

  private String description;

  private Long id;

  private FundNameDto fund;

  public String getName() {
    return fund != null ? fund.getName() : null;
  }
}

