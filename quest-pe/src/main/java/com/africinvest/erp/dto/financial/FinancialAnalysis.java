package com.africinvest.erp.dto.financial;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialAnalysis {

  private List<Long> countries;

  private List<Long> companies;

  private List<String> financialSector;

  private List<Long> funds;

  private List<String> quarter;

  private List<Long> sectors;

  private List<Integer> years;

  public FinancialAnalysis() {
    this.countries = new ArrayList<Long>();
    this.companies = new ArrayList<Long>();
    this.financialSector = new ArrayList<String>();
    this.funds = new ArrayList<Long>();
    this.quarter = new ArrayList<String>();
    this.sectors = new ArrayList<Long>();
    this.years = new ArrayList<Integer>();
  }
}
