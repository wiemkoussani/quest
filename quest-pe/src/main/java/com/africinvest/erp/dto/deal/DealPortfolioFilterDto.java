package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealPortfolioFilterDto {

  private List<ParameterDto> africinvestSector;

  private List<RegionDto> countries;

  private Date endExitDate;

  private Date endInvestDate;

  private List<AfricinvestEntityDto> fund;

  private List<OfficeDto> offices;

  private List<SectorDto> sector;

  private Date startExitDate;

  private Date startInvestDate;

  public DealPortfolioFilterDto() {
    this.africinvestSector = new ArrayList<ParameterDto>();
    this.countries = new ArrayList<RegionDto>();
    this.fund = new ArrayList<AfricinvestEntityDto>();
    this.offices = new ArrayList<OfficeDto>();
    this.sector = new ArrayList<SectorDto>();
  }
}
