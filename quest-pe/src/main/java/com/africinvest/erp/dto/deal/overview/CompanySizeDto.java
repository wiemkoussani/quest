package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.company.CompanyCustomIndicatorDto;
import com.africinvest.erp.dto.deal.KeyFiguresDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompanySizeDto {

  private Integer asOfYear;

  private Long asOfDate;

  private CurrencyDto financialsCurrency;
  
  private Double ebitda;

  private Double netIncome;

  private Long numberOfEmployees;

  private Double netEquity;

  private Double netDebt;

  private Double totalAssets;

  private Double turnover;

  private Double salaries;

  private ArrayList<KeyFiguresDto> keyFigures = new ArrayList<>();

  private ArrayList<CompanyCustomIndicatorDto> companyCustomIndicators = new ArrayList<>();

  private SubmittedFormDto customKeyFigures;
  private Double revenue;


}
