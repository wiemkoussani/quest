package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.domain.company.AlertParameters;
import com.africinvest.erp.dto.company.AlertParametersDto;
import com.africinvest.erp.dto.company.CompanyAndDealParameters;
import com.africinvest.erp.dto.configuration.AccessManagementParametersDto;
import com.africinvest.erp.dto.crm.ActivityParametersDto;
import com.africinvest.erp.dto.crm.OtherCompanyParametersDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ExitTermParameters;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistParametersDto;
import com.africinvest.erp.dto.fund.FundCashflowParametersDto;
import com.africinvest.erp.dto.fund.FundParametersDto;
import com.africinvest.erp.dto.fundRaising.EventParametersDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingParametersDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingParametersDto;
import com.africinvest.erp.dto.impactData.ImpactParameters;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleParameters;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.loan.LoanParametersDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.DefaultParameterConfigurationDto;
import com.africinvest.erp.dto.receivable.ReceivableParametersDto;
import com.africinvest.erp.dto.spv.SPVParameterDto;
import com.africinvest.erp.dto.userManagement.RoleParametersDto;
import com.africinvest.erp.dto.userManagement.UserParametersDto;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.Crm.IActivityParameterService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Crm.IOtherCompanyService;
import com.africinvest.erp.service.Deal.IExitOutlookService;
import com.africinvest.erp.service.Deliverables.ICatalogService;
import com.africinvest.erp.service.Deliverables.IDelivrableTaskService;
import com.africinvest.erp.service.Deliverables.ITemplateAffectationService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import com.africinvest.erp.service.Fund.*;
import com.africinvest.erp.service.Investor.IInvestorCashflowScheduleService;
import com.africinvest.erp.service.Parameter.IDealParameterService;
import com.africinvest.erp.service.Parameter.IInvestorCashflowTypeService;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.UserManagement.IRoleService;
import com.africinvest.erp.service.impactData.IImpactDataService;
import com.africinvest.erp.service.loan.ILoanService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.service.spv.ISPVService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class ParameterController {

  private final ISPVService spvService;
  private final IParameterService parameterService;
  private final IOverviewFieldsParameterService overviewFieldsParameterService;
  private final IAlertService alertService;
  private final IReceivableService receivableService;
  private final IInvestorCashflowTypeService investorCashFlowTypeService;
  private final IRoleService roleService;
  private final ILoanService loanService;
  private final IFundService fundService;
  private final IActivityService activityService;
  private final IOtherCompanyService otherCompanyService;
  private final IDealParameterService dealParameterService;
  private final IExitOutlookService exitService;
  private final IImpactDataService impactDataService;
  private final ICatalogService catalogService;
  private final IDelivrableTaskService deliverableTasksService;
  private final ITemplateService templateService;
  private final ITemplateAffectationService templateAffectationService;
  private final ICapitalCallAndDistService capitalCallService;
  private final IFundRaisingService fundRaisingService;
  private final IFundCashflowService fundCashflowService;
  private final IFundShareholdingService fundShareholdingService;
  private final IInvestorCashflowScheduleService investorCashflowScheduleService;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final IActivityParameterService activityParameterService;


  @GetMapping(value = "/alerts")
  public ResponseEntity<AlertParametersDto> getAlertParameters() {
    return new ResponseEntity<>(alertService.getAlertParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/alerts/filter")
  public ResponseEntity<AlertParameters> getAlertFilterParameters() {
    return new ResponseEntity<>(alertService.getAlertFilterParameter(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/receivable")
  public ResponseEntity<ReceivableParametersDto> getReceivableParameters(
      @RequestParam(name = "fundId", required = false) Long fundId
  ) {
    return new ResponseEntity<>(receivableService.getReceivableParameters(fundId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/receivable/filter")
  public ResponseEntity<ReceivableParametersDto> getReceivableFilterParameters() {
    return new ResponseEntity<>(
        receivableService.getReceivableFilterParameter(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/ic-approval-instruments")
  public ResponseEntity<List<ICApprovalInstrumentTypeDto>> getIcApprovalInstrumentParameters() {
    return new ResponseEntity<>(
        overviewFieldsParameterService.getICApprovalInstrumentType(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/loan")
  public ResponseEntity<LoanParametersDto> getLoanParameters() {
    return new ResponseEntity<>(
        loanService.getLoanParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/investor-cashflow-types")
  public ResponseEntity<List<InvestorCashflowTypeDto>> getInvestorCashFlowTypeDrawDown() {
    return new ResponseEntity<>(
        investorCashFlowTypeService.getInvestorCashflowTypes(), HttpStatus.OK);
  }

  @GetMapping(value = "/roles")
  public ResponseEntity<RoleParametersDto> getRoleParameters() {
    return new ResponseEntity<>(
        roleService.getRoleParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/users")
  public ResponseEntity<UserParametersDto> getUserParameters() {
    return new ResponseEntity<>(
        roleService.getUserParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/default-currencies")
  public ResponseEntity<CurrencyDto> getDefaultCurrency() {
    return new ResponseEntity<>(
        parameterService.getDefaultCurrency(), HttpStatus.OK);
  }


  @GetMapping(value = "/currencies")
  public ResponseEntity<List<CurrencyDto>> getCurrencies() {
    return new ResponseEntity<>(
        parameterService.getCurrencies(), HttpStatus.OK);
  }

  @GetMapping(value = "/default-configuration")
  public ResponseEntity<List<DefaultParameterConfigurationDto>> getDefaultParams() {
    return new ResponseEntity<>(
        parameterService.getDefaultParametersconfiguration(), HttpStatus.OK);
  }


  @GetMapping(value = "/timesheet-max-hours-working")
  public ResponseEntity<ParameterDto> getMaxHoursWorking() {
    return new ResponseEntity<>(
        parameterService.getMaxHoursWorking(),
        HttpStatus.OK);
  }


  @GetMapping(value = "/funds")
  public ResponseEntity<FundParametersDto> getFundsParameters() {
    return new ResponseEntity<>(
        fundService.getFundParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/activities")
  public ResponseEntity<ActivityParametersDto> getActivityParameters() {
    return new ResponseEntity<>(
        activityParameterService.getActivityParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/activity-types")
  public ResponseEntity<List<ParameterDto>> getActivityTypes() {
    return new ResponseEntity<>(
        activityParameterService.getActivityType(), HttpStatus.OK);
  }

  @GetMapping(value = "/other-companies")
  public ResponseEntity<OtherCompanyParametersDto> getOtherCompanyParameters() {
    return new ResponseEntity<>(
        otherCompanyService.getOtherCompanyParameters(), HttpStatus.OK);

  }

  @RequestMapping(value = "/companies-and-deals")
  public ResponseEntity<CompanyAndDealParameters> getCompaniesAndDealsParameters() {
    return new ResponseEntity<>(
        dealParameterService.getCompanyAndDealParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deal-exit-types")
  public ResponseEntity<List<ParameterDto>> getExitTypes() {
    return new ResponseEntity<>(exitService.getExitTypes(), HttpStatus.OK);

  }

  @GetMapping(value = "/deal-exit-term")
  public ResponseEntity<ExitTermParameters> getExitTermParameters() {
    return new ResponseEntity<>(exitService.getExitTermParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/impacts")
  public ResponseEntity<ImpactParameters> getImpactsParameters() {
    return new ResponseEntity<>(impactDataService.getImpactParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/spv")
  public ResponseEntity<SPVParameterDto> getSPVParameters() {
    return new ResponseEntity<>(
        spvService.getSPVParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/metrics")
  public ResponseEntity<MetricParametersDto> getMetricParameters() {
    return new ResponseEntity<>(catalogService.getMetricParameters(),
        HttpStatus.OK);

  }

  @GetMapping(value = "/tasks")
  public ResponseEntity<DeliverableTasksParametersDto> getTasksParameters() {
    return new ResponseEntity<>(deliverableTasksService.getDelivrableTasksParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/periods")
  public ResponseEntity<PeriodParameterDto> getPeriodParameter() {
    return new ResponseEntity<>(deliverableTasksService.getScenarioPeriodParameter(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/decimal-metrics")
  public ResponseEntity<TemplateDecimalParameters> getDecimalParameters() {
    return new ResponseEntity<>(
        this.templateService.getTemplateDecimalParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/template-affectations")
  public ResponseEntity<TemplateAffectationParameters> getTemplateAffectationParameters() {
    return new ResponseEntity<>(
        this.templateAffectationService.getTemplateAffectationParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/capital-calls-and-dists")
  public ResponseEntity<CapitalCallAndDistParametersDto> getCapitalCallAndDistParameters() {
    return new ResponseEntity<>(
        capitalCallService.getCapitalCallAndDistParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/fund-cashflows")
  public ResponseEntity<FundCashflowParametersDto> getFundCashFlowParameters(
      @RequestParam(name = "type", required = false, defaultValue = "investmentCashflow") String type) {
    return new ResponseEntity<>(
        fundCashflowService.getFundCashflowParameters(type), HttpStatus.OK);
  }

  @GetMapping(value = "/fund-raisings")
  public ResponseEntity<FundRaisingParametersDto> getFundRaisingParameters() {
    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/fund-raisings/action")
  public ResponseEntity<ActionParametersDto> getActionParameters() {
    return new ResponseEntity<>(
        fundRaisingService.getActionParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/fund-raisings/event")
  public ResponseEntity<EventParametersDto> getEventParameters() {
    return new ResponseEntity<>(
        fundRaisingService.getEventParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/fund-shareholding")
  public ResponseEntity<FundShareholdingParametersDto> getFundShareholdingParameters() {

    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingParameters(), HttpStatus.OK);
  }

  @RequestMapping("/cashflow-schedule")
  public ResponseEntity<InvestorCashflowScheduleParameters> getInvestorCashflowScheduleParameters() {
    return new ResponseEntity<>(
        investorCashflowScheduleService.getParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/access-management")
  public ResponseEntity<AccessManagementParametersDto> getParameters() {
    return new ResponseEntity<>(roleBasedAccessManagementService.getParameters(), HttpStatus.OK);
  }


}
