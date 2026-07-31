package com.africinvest.erp.dto.comparator;

import com.africinvest.erp.domain.financial.FinancialComparisonParameters;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComparatorParametersDto {

  private List<CompanyNameDto> companies;

  private List<LocationDto> countries;

  private List<ParameterDto> financialSectors;

  private List<FinancialComparisonParameters> financialComparisonParameters;

  private Long id;

  private String name;

  private List<GICSDto> sectorsGICS;

  public ComparatorParametersDto() {
    this.companies = new ArrayList<CompanyNameDto>();
    this.countries = new ArrayList<LocationDto>();
    this.financialSectors = new ArrayList<ParameterDto>();
    this.financialComparisonParameters = new ArrayList<FinancialComparisonParameters>();
    this.sectorsGICS = new ArrayList<GICSDto>();
  }
}
