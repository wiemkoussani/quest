package com.africinvest.erp.dto.receivable;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivableParametersDto {

  private List<CompanyNameDto> companies;

  private List<FundNameDto> funds;

  private List<AfricinvestEntityDto> beneficiaries ;

  private List<AfricinvestEntityDto> lenders;

  private List<ReceivableTypeParamDto> receivableTypes;

  private List<ReceivableTypeParamDto> payableTypes;

  private List<RegionDto> countries;

  private List<CurrencyDto> currencies;

  private List<AfricinvestEntityDto> investorsShareholdersAndCompanies;

  private List<AfricinvestEntityDto> fundsAndPortfolioFunds;

  public ReceivableParametersDto() {
    this.companies = new ArrayList<CompanyNameDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.beneficiaries = new ArrayList<>();
    this.lenders = new ArrayList<>();
    this.receivableTypes = new ArrayList<ReceivableTypeParamDto>();
    this.payableTypes = new ArrayList<ReceivableTypeParamDto>();
    this.countries = new ArrayList<RegionDto>();
    this.currencies = new ArrayList<CurrencyDto>();
    this.investorsShareholdersAndCompanies = new ArrayList<AfricinvestEntityDto>();
  }
}
