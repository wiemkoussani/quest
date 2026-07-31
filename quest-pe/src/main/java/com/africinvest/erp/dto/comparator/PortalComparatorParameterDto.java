package com.africinvest.erp.dto.comparator;

import com.africinvest.erp.domain.financial.PortalComparatorBloc;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PortalComparatorParameterDto {

  private Long id;

  private String name;

  private String type;

  private List<CompanyNameDto> companies;

  private List<CompanyNameDto> filteredCompanies;

  private List<Long> countries;

  private List<ParameterDto> financialSectors;

  private List<Long> sectorsGICS;

  private List<PortalComparatorBloc> financialComparisonParameters;

  private List<AfricinvestEntityDto> funds;

  private List<Double> xValues;

  private List<Double> yValues;

  private String xTitle;

  private String yTitle;

  public PortalComparatorParameterDto() {
    companies = new ArrayList<CompanyNameDto>();
    filteredCompanies = new ArrayList<CompanyNameDto>();
    countries = new ArrayList<Long>();
    financialSectors = new ArrayList<ParameterDto>();
    sectorsGICS = new ArrayList<Long>();
    financialComparisonParameters = new ArrayList<PortalComparatorBloc>();
    funds = new ArrayList<AfricinvestEntityDto>();
    xValues = new ArrayList<Double>();
    yValues = new ArrayList<Double>();
  }
}
