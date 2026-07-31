package com.africinvest.erp.dto.loan;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanValuationDto {

  private LoanPortionDto previousPortion;

  private LoanPortionDto nextPortion;

  private Date valuationDate;

  public LoanValuationDto() {

  }
}
