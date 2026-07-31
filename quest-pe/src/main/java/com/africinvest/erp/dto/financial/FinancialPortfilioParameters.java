package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialPortfilioParameters {

  private List<RegionDto> countries;

  private List<CompanyNameDto> companies;

  private List<ParameterDto> financialSector;

  private List<FinancialTypeDto> financialType;

  private List<SectorDto> sectors;

  public FinancialPortfilioParameters() {
    this.countries = new ArrayList<RegionDto>();
    this.companies = new ArrayList<CompanyNameDto>();
    this.financialSector = new ArrayList<ParameterDto>();
    this.financialType = new ArrayList<FinancialTypeDto>();
    this.sectors = new ArrayList<SectorDto>();
  }
}
