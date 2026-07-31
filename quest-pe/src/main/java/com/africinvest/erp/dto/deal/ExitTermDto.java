package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExitTermDto {

  private Long id;

  private ParameterDto exitType;

  private String exitCharacteristics;

  private Long withholdingTax;

  private Double salaries;

  private Double sales;

  private Double premoneyEval;

  private Double postmoneyEval;

  private Double netIncome;

  private Long numberOfEmployees;

  private Double netEquity;

  private Double netDebt;

  private Double totalAssets;

  private Long asOfDate;

  private CurrencyDto currency;

  private Double multipleEbitda;

  private Double priceEarning;

  private Double priceToBook;

  private Double multipleSales;

  private String multipleComment;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();
}
