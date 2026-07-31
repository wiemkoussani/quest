package com.africinvest.erp.dto.loan;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LoanSimulationVariationDto {

  private Integer firstPortionModifiedIndex;

  private List<LoanPortionDto> portions;

  private LoanDto loan;

  private List<Long> deletedPortions;

  private String selectedCurrency;

  public LoanSimulationVariationDto() {
    this.portions = new ArrayList<LoanPortionDto>();
    this.deletedPortions = new ArrayList<Long>();
  }
}
