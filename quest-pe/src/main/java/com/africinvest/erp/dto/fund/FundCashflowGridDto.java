package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundCashflowGridDto {

  private double amountInLcy;

  private double amountInFcy;

  private CompanyDto company;

  private Date date;

  private String desciption;

  private double exchangeRate;

  private FundNameDto fundName;

  private Long id;

  private Long numberOfShares;

  private double realized;

  private double pricePerShare;

  private InvestementCashflowTypeDto transactionNature;

  private List<DocumentDto> documents;

  private Long permissionLevel;

  public FundCashflowGridDto() {
    this.documents = new ArrayList<DocumentDto>();
  }
}
