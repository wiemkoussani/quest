package com.africinvest.erp.dto.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorFundsOwnership {

  private Long id;
  private String name;
  private Double amount;
  private float percentage;
  private String fundName;

  public InvestorFundsOwnership() {
  }

  public InvestorFundsOwnership(Long id, String name) {
    this.id = id;
    this.name = name;
    this.amount = 0d;
    this.percentage = 0f;
    this.fundName = "";
  }

  public InvestorFundsOwnership(Long id, String name, Double amount, float percentage) {
    this.id = id;
    this.name = name;
    this.amount = amount;
    this.percentage = percentage;
    this.fundName = "";
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof InvestorFundsOwnership dto) {
      if (dto.getId().equals(this.id)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public void addAmounts(Double amount) {
    this.amount += amount;
  }
}
