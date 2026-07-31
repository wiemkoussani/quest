package com.africinvest.erp.dto.parameter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialTypeDto {

  private boolean active;

  private Long id;

  private boolean reduced;

  private String value;

  private Integer sortRank;

  public FinancialTypeDto() {
    this.active = true;
  }
}
