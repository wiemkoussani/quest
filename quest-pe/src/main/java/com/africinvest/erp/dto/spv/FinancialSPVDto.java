package com.africinvest.erp.dto.spv;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialSPVDto {

  private Double capital;

  private Double cashAndCashEquivalent;

  private Date creationDate;

  private CurrencyDto currency;

  private Date date;

  private Double debt;

  private Double dividendRevenue;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private Double financialCost;

  private Long id;

  private Double interestRevenue;

  private Double investmentInDebt;

  private Double investmentInEquity;

  private Double netIncome;

  private Double otherLiabilities;

  private Double professionalFees;

  private Double realizedUnrealizedCapitalGain;

  private Double receivables;

  private Double reserves;

  private SPVNameDto spv;

  private Double totalAsset;

  private Double totalShareholdersFunds;

  private Double totalShareholdersFundsAndLiabilities;
}
