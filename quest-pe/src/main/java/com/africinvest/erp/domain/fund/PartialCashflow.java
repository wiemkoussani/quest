package com.africinvest.erp.domain.fund;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartialCashflow {

  private double amount;

  private Date date;

  public PartialCashflow(Date date, double amount) {
    super();
    this.date = date;
    this.amount = amount;
  }
}
