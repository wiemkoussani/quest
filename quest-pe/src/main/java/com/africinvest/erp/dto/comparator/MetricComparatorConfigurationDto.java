package com.africinvest.erp.dto.comparator;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricComparatorConfigurationDto {

  private Long id;

  private String name;

  private String type;

  private List<CompanyNameDto> companies;

  private List<CompanyNameDto> filteredCompanies;

  private List<Long> countries;

  private List<Long> sectorsGICS;

  private List<MetricComparatorBlocDto> blocs;

  private List<AfricinvestEntityDto> funds;

  private ComparatorChartConfigurationDto chartConfiguration;

  public MetricComparatorConfigurationDto() {
    this.companies = new ArrayList<CompanyNameDto>();
    this.filteredCompanies = new ArrayList<CompanyNameDto>();
    this.countries = new ArrayList<Long>();
    this.sectorsGICS = new ArrayList<Long>();
    this.blocs = new ArrayList<MetricComparatorBlocDto>();
    this.funds = new ArrayList<AfricinvestEntityDto>();
  }
}
