package com.africinvest.erp.dto.cashflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowDistributionStatsDto {

  private String name;

  private double amount;

  private List<CashflowDistributionStatsDto> nodes;

  public CashflowDistributionStatsDto() {
    this.amount = 0;
    this.nodes = new ArrayList<CashflowDistributionStatsDto>();
  }

  public CashflowDistributionStatsDto(String name) {
    this();
    this.name = name;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof CashflowDistributionStatsDto fundCashflowStatsDto) {
      if (fundCashflowStatsDto.getName().equalsIgnoreCase(this.name)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public void addAmount(Double amount) {
    this.amount += amount;
  }

}
