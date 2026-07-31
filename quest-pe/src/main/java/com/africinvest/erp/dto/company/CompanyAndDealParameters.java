package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyAndDealParameters {

  private List<ParameterDto> africinvestSectors;

  private List<RegionDto> countries;

  private List<ParameterDto> financialSectors;

  private List<FundNameDto> funds;

  private List<InvestmentTypeDto> investmentTypes;

  private List<OfficeDto> offices;

  private List<SectorDto> sectors;

  private List<ParameterDto> sourceTypes;

  private List<CurrencyDto> currencies;

  private CurrencyDto defaultCurrency;

  private boolean editableDealCurrency;

  public CompanyAndDealParameters() {
    this.africinvestSectors = new ArrayList<ParameterDto>();
    this.countries = new ArrayList<RegionDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.investmentTypes = new ArrayList<>();
    this.offices = new ArrayList<OfficeDto>();
    this.sectors = new ArrayList<SectorDto>();
    this.sourceTypes = new ArrayList<ParameterDto>();
    this.financialSectors = new ArrayList<ParameterDto>();
    this.currencies = new ArrayList<CurrencyDto>();
  }
}
