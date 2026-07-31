package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.commons.ChangingStatusFieldsParameterDto;
import com.africinvest.erp.dto.commons.EnhancementParametersDto;
import com.africinvest.erp.dto.commons.FeesParameters;
import com.africinvest.erp.dto.company.AffiliateParametersDto;
import com.africinvest.erp.dto.company.CoInvestorParametersDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealFilterParametersDto;
import com.africinvest.erp.dto.deal.DealOverviewParametersDto;
import com.africinvest.erp.dto.deal.DealParameters;
import com.africinvest.erp.dto.deal.DealSnapshotFilterParametersDto;
import com.africinvest.erp.dto.deal.DealTeamParametersDto;
import com.africinvest.erp.dto.deal.IncidentParametersDto;
import com.africinvest.erp.dto.deal.SummarizedDealParameters;
import com.africinvest.erp.dto.esg.CertificationParametersDto;
import com.africinvest.erp.dto.esg.RiskRatingParametersDto;
import com.africinvest.erp.dto.parameter.OtherParameterDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IFeesService;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Parameter.IDealParameterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class DealParameterController {

  private final IDealParameterService dealParameterService;
  private final ICompanyParameterService companyParameterService;
  private final IFeesService feesService;


  @GetMapping(value = "/deal-overview")
  public ResponseEntity<DealOverviewParametersDto> getDealOverviewParameters() {
    return new ResponseEntity<>(
        dealParameterService.getDealOverviewParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/investment-types")
  public ResponseEntity<List<InvestmentTypeDto>> getInvestmentTypesParameters() {
    return new ResponseEntity<>(
        dealParameterService.getInvestmentTypesParameter(), HttpStatus.OK);
  }

  @GetMapping(value = "/deal-info-details")
  public ResponseEntity<DealOverviewParametersDto> getDealInfoParameters() {
    return new ResponseEntity<>(
        dealParameterService.getDealInfoParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/enhancement")
  public ResponseEntity<EnhancementParametersDto> getEnhancementParameters() {
    return new ResponseEntity<>(
        dealParameterService.getEnhancementParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/risk-rating")
  public ResponseEntity<RiskRatingParametersDto> getRiskRatingParameters() {
    return new ResponseEntity<>(
        dealParameterService.getRiskRatingParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/{dealId}/certification")
  public ResponseEntity<CertificationParametersDto> getCertificationParameters(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          dealParameterService.getCertificationParameters(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/incident")
  public ResponseEntity<IncidentParametersDto> getIncidentParameters() {
    return new ResponseEntity<>(
        dealParameterService.getIncidentParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/deal-info")
  public ResponseEntity<List<OtherParameterDto>> getDealInfoParams() {
    return new ResponseEntity<>(
        companyParameterService.getOtherParamBySection(ParameterSectionEnum.DEAL_INFO),
        HttpStatus.OK);
  }

  @GetMapping(value = "/affiliate")
  public ResponseEntity<AffiliateParametersDto> getAffiliateParameters() {
    return new ResponseEntity<>(
        dealParameterService.getAffiliateParameters(), HttpStatus.OK);
  }


  @GetMapping(value = "/co-investors")
  public ResponseEntity<CoInvestorParametersDto> getCoInvestorParameters() {
    return new ResponseEntity<>(
        dealParameterService.getCoInvestorParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deal-teams")
  public ResponseEntity<DealTeamParametersDto> getDealTeamParameters() {
    return new ResponseEntity<>(dealParameterService.getDealTeamParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deal-teams/{workflowId}")
  public ResponseEntity<DealTeamParametersDto> getDealTeamParameters(@PathVariable Long workflowId) {
    return new ResponseEntity<>(dealParameterService.getLastDealTeamParametersByWorkflow(workflowId), HttpStatus.OK);
  }


  @RequestMapping(value = "/deals")
  public ResponseEntity<DealParameters> getDealParameters() {
    return new ResponseEntity<>(
        dealParameterService.getDealParameters(), HttpStatus.OK);
  }

  @RequestMapping(value = "/deals/summarized/{companyId}")
  public ResponseEntity<SummarizedDealParameters> getSummarizedDealParameters(
      @PathVariable Long companyId) {
    return new ResponseEntity<>(dealParameterService.getSummarizedDealParameters(companyId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/deals/filter")
  public ResponseEntity<DealFilterParametersDto> getDealFilterParameters(
      @RequestParam(name = "portfolio", required = false, defaultValue = "false") boolean isPortfolio) {
    return new ResponseEntity<>(
        dealParameterService.getDealFilterParameters(isPortfolio), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/snapshot/filter")
  public ResponseEntity<DealSnapshotFilterParametersDto> getDealSnapshotFilterParameters() {
    return new ResponseEntity<>(
        dealParameterService.getDealSnapshotFilterParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/fields-to-validate")
  public ResponseEntity<ChangingStatusFieldsParameterDto> getFieldToValidateParameters() {

    return new ResponseEntity<>(
        dealParameterService.getFieldValidationToChangeDealStatusParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/fees")
  public ResponseEntity<FeesParameters> getFeesParameters() {
    return new ResponseEntity<>(
        feesService.getFeesParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/source-type")
  public ResponseEntity<List<ParameterDto>> getdealInfoParameters() {
    return new ResponseEntity<>(
        dealParameterService.getDealSourceParameters(), HttpStatus.OK);
  }
}
