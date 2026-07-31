package com.africinvest.erp.dto.loan;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanPortionShortcutDto {

  private Long id;

  private Date repaymentDate;

  private Double principal;

  private Double interests;

  private Double totalRepayment;

  private LoanShortcutDto loan;

  public LoanPortionShortcutDto() {

  }
}
