package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowValues {

  private String totalValuePerShareExitCommitted = "0.0";
  private String quantityOfSharesExitedCommitted = "0.0";
  private MultiCurrencyAmount transactionFeeDueNet= new MultiCurrencyAmount();
  private MultiCurrencyAmount dividendsDueNet= new MultiCurrencyAmount();
  private MultiCurrencyAmount boardAllowanceFeeDueNet = new MultiCurrencyAmount();
}
