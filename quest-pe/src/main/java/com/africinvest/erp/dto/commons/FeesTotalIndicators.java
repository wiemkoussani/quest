package com.africinvest.erp.dto.commons;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeesTotalIndicators {

  private Double totalApprovedBudgetInLcy = 0.0;
  private Double totalEquivalentInEuro = 0.0;
  private Double totalInvoicedInLcy = 0.0;
  private Double totalPaidInLcy = 0.0;
  private Double totalPaidInFcy = 0.0;

  public void addTotalApprovedBudgetInLcy(Double totalApprovedBudgetInLcy) {
    this.totalApprovedBudgetInLcy += totalApprovedBudgetInLcy;
  }

  public void addTotalInvoicedInLcy(Double totalInvoicedInLcy) {
    this.totalInvoicedInLcy += totalInvoicedInLcy;
  }

  public void addTotalPaidInLcy(Double totalPaidInLcy) {
    this.totalPaidInLcy += totalPaidInLcy;
  }

  public void addTotalPaidInFcy(Double totalPaidInFcy) {
    this.totalPaidInFcy += totalPaidInFcy;
  }
}
