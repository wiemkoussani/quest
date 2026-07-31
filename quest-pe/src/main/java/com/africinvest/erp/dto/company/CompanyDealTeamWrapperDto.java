package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.deal.DealTeamDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CompanyDealTeamWrapperDto {

  private Long taskId;

  private CompanyDto company;

  private CompanySummaryDto companySummary;

  private CompanyDetailsDto companyExcelImportDetails;

  private DealDto deal;

  private DealDetailsDto dealExcelImportDetails;

  private DealTeamDto team;

  private List<TeamMemberInstanceDto> teamMemberInstanceList;

  private CustomWorkflowDto selectedWorkflow;

  private SubmittedFormDto overviewSubmittedForm;

  public CompanyDealTeamWrapperDto(CompanyDto company, CompanySummaryDto companySummary,
                                   CompanyDetailsDto companyExcelImportDetails, DealDto deal, DealTeamDto team,
                                   List<TeamMemberInstanceDto> teamMemberInstanceList, CustomWorkflowDto selectedWorkflow) {
    this.company = company;
    this.companySummary = companySummary;
    this.companyExcelImportDetails = companyExcelImportDetails;
    this.deal = deal;
    this.team = team;
    this.teamMemberInstanceList = teamMemberInstanceList;
    this.selectedWorkflow = selectedWorkflow;
  }

  public CompanyDealTeamWrapperDto(CompanyDto company, CompanySummaryDto companySummary,
                                   CompanyDetailsDto companyExcelImportDetails, DealDto deal,
                                   DealDetailsDto dealExcelImportDetails, DealTeamDto team,
                                   List<TeamMemberInstanceDto> teamMemberInstanceList, CustomWorkflowDto selectedWorkflow) {
    this.company = company;
    this.companySummary = companySummary;
    this.companyExcelImportDetails = companyExcelImportDetails;
    this.deal = deal;
    this.dealExcelImportDetails = dealExcelImportDetails;
    this.team = team;
    this.teamMemberInstanceList = teamMemberInstanceList;
    this.selectedWorkflow = selectedWorkflow;
  }

  public CompanyDealTeamWrapperDto() {
    this.teamMemberInstanceList = new ArrayList<>();
  }
}
