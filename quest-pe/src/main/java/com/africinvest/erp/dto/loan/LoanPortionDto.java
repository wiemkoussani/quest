package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.receivable.ReceivableDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanPortionDto {

  private Long id;

  private Date repaymentDate;

  private Double restCapital;

  private Double principal;

  private Double periodCoeff;

  private Double interestRate;

  private Double interests;

  private Double interestsCapitalization;

  private Double totalInterests;

  private Double totalRepayment;

  private LoanShortcutDto loan;

  private ReceivableDto receivableDto;

  public LoanPortionDto() {
    this.receivableDto = new ReceivableDto();
  }

}
