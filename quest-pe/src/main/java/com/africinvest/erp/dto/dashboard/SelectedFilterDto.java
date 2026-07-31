package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class SelectedFilterDto {

  private Long id;
  private List<FundDto> funds;
  private List<CompanyDto> companies;
  private List<LocationDto> locations;
  private List<OfficeDto> officeInCharge;
  private List<StatusDto> status;
  private List<GICSDto> sectors;
  private List<OperationDto> operationTypes;
  private List<InvestorDto> investors;
  private List<ParameterDto> investementRanges;

  private List<ParameterDto> eAndsCategories;

  private List<ParameterDto> exitTypes;
  private String startDate;
  private String endDate;

  private Date cashflowStartDate;

  private Date cashflowEndDate;

  private Date startInvestDate;

  private Date endInvestDate;

  private Date startExitDate;

  private Date endExitDate;

  public SelectedFilterDto() {
    this.funds = new ArrayList<>();
    this.companies = new ArrayList<>();
    this.locations = new ArrayList<>();
    this.officeInCharge = new ArrayList<>();
    this.status = new ArrayList<>();
    this.sectors = new ArrayList<>();
    this.operationTypes = new ArrayList<>();
    this.investors = new ArrayList<>();
    this.investementRanges = new ArrayList<>();
    this.exitTypes = new ArrayList<>();
    this.startDate = "";
    this.endDate = "";
  }
}
