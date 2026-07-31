package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyParameters {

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

  private List<ParameterDto> scorings;

  private List<ParameterDto> grades;

  private List<ParameterDto> businessModelType;

  private List<ParameterDto> otherTypes;

  private List<ParameterDto> dealTypes;

  private List<ParameterDto> investorTypes;

  private List<OtherGovernorateDto> governorates;

  public CompanyParameters() {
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
    this.scorings = new ArrayList<ParameterDto>();
    this.grades = new ArrayList<ParameterDto>();
    this.businessModelType = new ArrayList<ParameterDto>();
    this.otherTypes = new ArrayList<ParameterDto>();
    this.investorTypes = new ArrayList<ParameterDto>();
    this.governorates = new ArrayList<OtherGovernorateDto>();
  }
}
