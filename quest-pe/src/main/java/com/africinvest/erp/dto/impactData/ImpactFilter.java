package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.loan.LocationDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactFilter {

  private List<LocationDto> locations;

  private List<AfricinvestEntityDto> fund;

  private List<CompanyDto> companies;

  private Long firstYear;

  private Long lastYear;

  public ImpactFilter() {

    this.locations = new ArrayList<LocationDto>();
    this.companies = new ArrayList<CompanyDto>();
    this.fund = new ArrayList<AfricinvestEntityDto>();
  }
}
