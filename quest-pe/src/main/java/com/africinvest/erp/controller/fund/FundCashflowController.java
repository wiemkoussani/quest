package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.cashflow.CashflowsSubFundsAndScopes;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IAfricinvestEntityCompanyService;
import com.africinvest.erp.service.Fund.ICashflowInsightService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-cashflows")
public class FundCashflowController {


  private final IFundCashflowService fundCashflowService;
  private final IForexService forexService;
  private final ICashflowInsightService cashflowInsightService;
  private final IInvestorPortalService investorPortalService;
  private final IAfricinvestEntityCompanyService africinvestEntityCompanyService;


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<FundCashflowLiteDto>> getCashflowPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FundCashflowFilterDto filter) {

    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        fundCashflowService.getCashflowPage(filter, page, itemPerPage, specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<FundCashflowLiteDto>> getCashflowPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) int revisionId,
      @RequestBody FundCashflowFilterDto filter) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    return new ResponseEntity<>(
        fundCashflowService.getCashflowPage(filter, page, itemPerPage, specificationConfig,
            revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<FundCashflowGridDto>> getFilteredFundCashflow(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody FundCashflowFilterDto filter) {
    return new ResponseEntity<>(
        fundCashflowService.getFilteredFundCashflow(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addFundCashflow')")
  public ResponseEntity<Object> saveFundCashflow(
      @RequestBody FundCashflowDto fundCashflowDto) {
    if (fundCashflowDto == null) {
      return ResponseEntity.badRequest().build();
    }
    try {
      FundCashflowDto result =
              fundCashflowService.saveFundCashflow(fundCashflowDto);

      return ResponseEntity.status(HttpStatus.CREATED).body(result);

    } catch (InvestmentThresholdExceededException ex) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .body("INVESTMENT_THRESHOLD_EXCEEDED");

    }
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundCashflowGridDto>> getFundContactsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(fundCashflowService.getFundCashflowPage(page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping("/investmentRate")
  public ResponseEntity<BigDecimal> getInvestmentRateParam()
  {
    return new ResponseEntity<>(fundCashflowService.getInvestmentRateParam(),
            HttpStatus.OK);
  }

  @GetMapping(value = "/{fundCashflowId}")
  public ResponseEntity<FundCashflowDto> getFundCashflows(@PathVariable Long fundCashflowId) {
    new ResponseEntity<FundCashflowDto>(HttpStatus.BAD_REQUEST);
    ResponseEntity<FundCashflowDto> responseEntity;
    responseEntity = new ResponseEntity<>(fundCashflowService.getFundCashflowById(fundCashflowId),
        HttpStatus.OK);
    return responseEntity;
  }

  @DeleteMapping(value = "/{fundCashflowId}")
  public ResponseEntity<Void> deleteFundCashflow(@PathVariable Long fundCashflowId) {
    try {
      fundCashflowService.deleteFundCashflow(fundCashflowId);
      return new ResponseEntity<>(HttpStatus.ACCEPTED);
    } catch (ReceivableRelatedCashflowException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping(value = "/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<FundCashflowGridDto>> getFundCashflowByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundCashflowService.getFundCashflowByFundId(fundId, page, itemPerPage), HttpStatus.OK);

  }

  @GetMapping(value = "/funds/validation/{fundId}/companies/{companyId}")
  public ResponseEntity<Map<String, Boolean>> fundAndCompanyValidation(@PathVariable Long fundId,
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        fundCashflowService.fundAndCompanyValidation(fundId, companyId), HttpStatus.OK);
  }

  @GetMapping(value = "/funds/validation/{fundId}/fundShareholder/{fundShareholderInvestorId}")
  public ResponseEntity<Map<String, Boolean>> fundAndShareholderInvestorValidation(@PathVariable Long fundId,
      @PathVariable Long fundShareholderInvestorId) {
    return new ResponseEntity<>(
        fundCashflowService.fundAndShareholderInvestorValidation(fundId, fundShareholderInvestorId, false), HttpStatus.OK);
  }

  @GetMapping(value = "/funds/receivable/validation/{fundId}/fundShareholder/{fundShareholderInvestorId}")
  public ResponseEntity<Map<String, Boolean>> receivableCheckFundAndShareholderInvestorValidation(@PathVariable Long fundId,
      @PathVariable Long fundShareholderInvestorId) {
    return new ResponseEntity<>(
        fundCashflowService.fundAndShareholderInvestorValidation(fundId, fundShareholderInvestorId, true), HttpStatus.OK);
  }

  @PostMapping(value = "/company-fund/validation/{fundId}/{companyId}")
  public ResponseEntity<Boolean> isFundAndCompanyCashFlowValidated(
      @PathVariable(required = false) Long fundId,
      @PathVariable(required = false) Long companyId) {
    boolean isValid = africinvestEntityCompanyService.isCompanyAndFundWithActiveFundCashflowAccess(fundId, companyId);
    return new ResponseEntity<>(isValid, HttpStatus.OK);
  }

  @GetMapping(value = "/funds/last-valuation/{fundId}/companies/{companyId}")
  public ResponseEntity<ResultListWrapper<FundCashflowDto>> getCashflowswithlastValuation(
      @PathVariable Long companyId, @PathVariable Long fundId) {
    return new ResponseEntity<>(
        fundCashflowService.getCashflowswithlastValuation(fundId, companyId), HttpStatus.OK);
  }


  @GetMapping(value = "/fields")
  public ResponseEntity<Map<String, List<FieldConfigurationShortcutDto>>> getCashflowFields() {
    return new ResponseEntity<>(
        fundCashflowService.getCashflowFields(), HttpStatus.OK);
  }

  @GetMapping(value = "/country-region-chart/{investorId}")
  public ResponseEntity<List<ReportingDistributionDto>> getOverallCountryRegionPercentageByInvestor(@PathVariable Long investorId) {
    return new ResponseEntity<>(
        investorPortalService.getCountryPercentage(investorId), HttpStatus.OK);

  }

  @GetMapping(value = "/country-region-chart/fund/{fundId}")
  public ResponseEntity<List<ReportingDistributionDto>> getCountryRegionPercentageByFund(@PathVariable Long fundId) {
    return new ResponseEntity<>(
        fundCashflowService.getAllCountryPercentageByFund(fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/sector/{investorId}")
  public ResponseEntity<List<ReportingDistributionDto>> getOverallSectorPercentageByInvestor(@PathVariable Long investorId) {

    return new ResponseEntity<>(
        investorPortalService.getOverallSectorPercentage(investorId), HttpStatus.OK);

  }

  @GetMapping(value = "/country-of-operations/{investorId}")
  public ResponseEntity<List<ReportingDistributionDto>> getOverallCountryOfOperationsPercentageByInvestor(@PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorPortalService.getOverallCountryPercentage(investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/country-region-chart/{fundId}/{investorId}")
  public ResponseEntity<List<ReportingDistributionDto>> getCountryRegionPercentageByFundIdAndInvestor(
      @PathVariable Long investorId,
      @PathVariable Long fundId,
      @RequestParam(required = false) Long calculationDateAsTimeStamp) {
    Date calculationDate =
        calculationDateAsTimeStamp == null ? new Date() : new Date(calculationDateAsTimeStamp);
    return new ResponseEntity<>(
        investorPortalService.getCountryRegionPercentageByFundId(fundId, calculationDate, investorId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/convert/instrument/{instrumentId}")
  public ResponseEntity<Double> convertAmountFromSourceCYToTargetCY(@RequestParam("amount") Double amount,
      @RequestParam("entityID") Long entityID,
      @RequestParam("entityType") String entityType,
      @PathVariable Long instrumentId) {

    try {
      Double convertedAmount = fundCashflowService.convertAmountFromSourceCYToTargetCY(amount, instrumentId, entityID, entityType);
      return new ResponseEntity<>(convertedAmount, HttpStatus.OK);
    } catch (CompanyCurrencyNotFoundException cc) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (FundCurrencyNotFoundException fc) {
      return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
  }

  @GetMapping(value = "/{dealId}/{fundId}/ai-insight")
  public ResponseEntity<AiInsightDTO> getCashflowAiInsight(
      @PathVariable Long dealId,
      @PathVariable Long fundId, Principal principal
  ){
    return ResponseEntity.ok(cashflowInsightService.analyseCashflowUsingAi(dealId, fundId, principal));
  }

  @GetMapping(value = "/calculation-method/{fundId}/{companyId}")
  public ResponseEntity<CalculationMethodEnum> getCalculationMethod(@PathVariable Long fundId, @PathVariable Long companyId)
      throws JsonProcessingException, CompanyNotFoundException, DealNotFoundException {
    return new ResponseEntity<>(fundCashflowService.getCalculationMethod(fundId, companyId), HttpStatus.OK);
  }
  @GetMapping(value = "/investment-cashflows-sub-funds-and-scopes/{fundId}/{companyId}")
  public ResponseEntity<CashflowsSubFundsAndScopes> getInvestmentCashflowsSubFundsAndScopesByDeal
          (@PathVariable Long fundId, @PathVariable Long companyId)
  {
    return new ResponseEntity<>(fundCashflowService.getInvestmentCashflowsSubFundsAndScopesByDeal(fundId, companyId), HttpStatus.OK);
  }

  @GetMapping(value = "/cashflow-auto-derived-value/{instrumentId}/{fundId}/{companyId}")
  public ResponseEntity<List<CashflowFieldSingularValue>> getCashflowAutoDerivedValue(
      @PathVariable Long instrumentId,
      @PathVariable Long fundId,
      @PathVariable Long companyId,
      @RequestParam(name = "code", required = true) String code,
      @RequestParam(name = "date", required = true) long date,
      @RequestParam(name = "sourceFieldKey", required = true) String sourceFieldKey,
      @RequestParam(name = "derivedValueFromTheSameInstrument", required = true) boolean derivedValueFromTheSameInstrument,
      @RequestParam(name = "cashflowSelectionCriteria", required = true) CashflowSelectionCriteria cashflowSelectionCriteria



      ) {
    return new ResponseEntity<>(fundCashflowService.getCashflowAutoDerivedValue(instrumentId, code, new Date(date),
            sourceFieldKey,fundId ,companyId,derivedValueFromTheSameInstrument,cashflowSelectionCriteria ), HttpStatus.OK);
  }

    @GetMapping(value = "/exists-by-instrument/{instrumentId}")
    public ResponseEntity<Boolean> existsCashflowByInstrumentId(@PathVariable Long instrumentId)
            {
        return new ResponseEntity<>(fundCashflowService.existsCashflowByInstrumentId(instrumentId), HttpStatus.OK);
    }

    @GetMapping(value = "/exists-by-fund/{fundId}")
    public ResponseEntity<Boolean> existsCashflowByFundId(@PathVariable Long fundId)
    {
        return new ResponseEntity<>(fundCashflowService.existsCashflowByFundId(fundId), HttpStatus.OK);
    }

  @GetMapping(value = "/by-deal")
  public ResponseEntity<List<FundCashflowLiteDto>> getFundCashflowListBydeal(
          @RequestParam(name = "fundId", required = true) Long fundId,
          @RequestParam(name = "companyId", required = true) Long companyId

  )
  {
    return new ResponseEntity<>(fundCashflowService.getFundCashflowListByDeal(fundId,companyId), HttpStatus.OK);
  }

  @GetMapping(value = "/by-instrument")
  public ResponseEntity<List<FundCashflowLiteDto>> getFundCashflowListByInstrument(
          @RequestParam(name = "instrumentId", required = true) Long instrumentId
  )
  {
    return new ResponseEntity<>(fundCashflowService.getFundCashflowListByInstrument(instrumentId), HttpStatus.OK);
  }

  @GetMapping(value = "/closestForex")
  public ResponseEntity<ForexDto> getClosestForex(
          @RequestParam(name = "date", required = true) Long calculationDate
  )
  {
    return new ResponseEntity<>(forexService.getClosestForex(new  Date(calculationDate)), HttpStatus.OK);
  }


}
