package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealOverviewParametersDto {

  private List<ParameterDto> africinvestSectors;

  private List<ParameterDto> companyStatus;

  private List<RegionDto> countries;

  private List<CurrencyDto> currencies;

  private List<ParameterDto> eAndsCategories;

  private List<ParameterDto> financialSectors;

  private List<ParameterDto> legalForms;

  private List<ParameterDto> monitoringCategories;

  private List<OfficeDto> offices;

  private List<SectorDto> sectors;

  private List<ParameterDto> dealQualities;

  private List<FundNameDto> funds;

  private List<InvestmentTypeDto> investmentTypes;

  private List<ParameterDto> operationTypes;

  private List<OrderedParameterDto> hotDeal;

  private List<ParameterDto> sourceTypes;

  private List<ParameterDto> subStatus;

  private List<SPVNameDto> spvs;

  private List<AIUserDto> aiUsers;

  private List<ParameterDto> businessModelType;

  private List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes;

  private List<ParameterDto> investmentTypeEkuity;

  private List<ParameterDto> investmentRange;

  private CurrencyDto defaultCurrency;

  public DealOverviewParametersDto() {
    this.africinvestSectors = new ArrayList<ParameterDto>();
    this.companyStatus = new ArrayList<ParameterDto>();
    this.countries = new ArrayList<RegionDto>();
    this.currencies = new ArrayList<CurrencyDto>();
    this.eAndsCategories = new ArrayList<ParameterDto>();
    this.legalForms = new ArrayList<ParameterDto>();
    this.monitoringCategories = new ArrayList<ParameterDto>();
    this.offices = new ArrayList<OfficeDto>();
    this.sectors = new ArrayList<SectorDto>();
    this.financialSectors = new ArrayList<ParameterDto>();
    this.dealQualities = new ArrayList<ParameterDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.investmentTypes = new ArrayList<>();
    this.operationTypes = new ArrayList<ParameterDto>();
    this.hotDeal = new ArrayList<OrderedParameterDto>();
    this.sourceTypes = new ArrayList<ParameterDto>();
    this.subStatus = new ArrayList<ParameterDto>();
    this.spvs = new ArrayList<SPVNameDto>();
    this.aiUsers = new ArrayList<AIUserDto>();
    this.businessModelType = new ArrayList<ParameterDto>();
    this.icApprovalInstrumentTypes = new ArrayList<ICApprovalInstrumentTypeDto>();
    this.investmentTypeEkuity = new ArrayList<ParameterDto>();
    this.investmentRange = new ArrayList<ParameterDto>();
  }
}
