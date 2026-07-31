package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.FundPerformance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.valuation.ValuationExportDto;
import com.africinvest.erp.dto.fund.FundValuationWrapper;
import com.africinvest.erp.dto.fund.ValuationFilterDto;
import com.africinvest.erp.dto.fund.ValuationHistoryDto;
import com.africinvest.erp.dto.fund.ValuationParametersDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundValuationInsightService;
import com.africinvest.erp.service.Fund.IValuationSimulator;
import com.africinvest.erp.service.exportExcelCSV.valuation.IValuationExportService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.util.Date;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/valuations")
public class ValuationController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final IFundPerformanceSimulator fundPerformanceSimulator;

  private final IValuationSimulator valuationSimulator;

  private final IValuationExportService valuationExportServiceImpl;

  private final IFundValuationInsightService fundValuationInsightService;

  @PostMapping(value = "/funds/performance/{fundId}")
  public ResponseEntity<FundPerformance> evaluateFund(
      @PathVariable Long fundId, @RequestBody ValuationParametersDto valuationDto) {
    ResponseEntity<FundPerformance> responseEntity;
    try {
      FundPerformance fundPerformance =
          valuationSimulator.simulateFundPerformanceValuation(fundId, valuationDto);
      responseEntity = new ResponseEntity<>(fundPerformance, HttpStatus.OK);
    } catch (FundNotFoundException fundNotFoundEx) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    return responseEntity;
  }

  @PostMapping(value = "/funds/{fundId}")
  public ResponseEntity<ValuationHistoryDto> saveValuationHistory(
      @PathVariable Long fundId, @RequestBody FundValuationWrapper valuationWrapper) {
    ResponseEntity<ValuationHistoryDto> responseEntity =
        new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (valuationWrapper != null) {
      try {
        responseEntity =
            new ResponseEntity<>(
                fundPerformanceSimulator.saveValuationHistory(
                    fundId,
                    valuationWrapper.getValuationParameter(),
                    valuationWrapper.getFundPerformance(),
                    valuationWrapper.getId()),
                HttpStatus.OK);
      } catch (FundNotFoundException ex) {
        new ResponseEntity<ValuationHistoryDto>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @GetMapping(value = "/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getValuationHistory(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistoryByFundId(fundId, page, itemPerPage, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/allFunds/{fundId}")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getValuation(@PathVariable Long fundId) {

    return new ResponseEntity<>(
        fundPerformanceSimulator.getAllValuationHistoryByFundId(fundId, null),
        HttpStatus.OK);

  }

  @GetMapping(value = "/funds/{fundId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>>
  getValuationHistoryAtSpecififcRevision(
      @PathVariable Long fundId,
      @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20")
      int itemPerPage) {
    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistoryByFundId(fundId, page, itemPerPage, revisionId),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getFiltredValuationHistory(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody(required = false) ValuationFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);

    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistory(
            pageRequest, specificationConfig, filter),
        HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getAllValuationHistory(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);

    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistory(pageRequest, specificationConfig, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/investors")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getValuationByInvestor(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistoryByInvestor(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/investors")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getPortalValuationByInvestor(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistoryByInvestor(page, itemPerPage), HttpStatus.OK);
  }

  @PostMapping(value = "/export")
  public ResponseEntity<DocumentDto> exportValuationList(
      HttpServletResponse response,
      HttpServletRequest request,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ValuationExportDto valuationExportDto) {

    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);

    try {
      return new ResponseEntity<>(
          valuationExportServiceImpl.exportEnhancedValuationList(
              request, response, valuationExportDto, specificationConfig, pageRequest),
          HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @RequestMapping(value = "/calculate-dates")
  public ResponseEntity<List<Date>> getAllValuationHistoryDate() {
    return new ResponseEntity<>(
        fundPerformanceSimulator.getAllValuationHistoryDate(), HttpStatus.OK);
  }

  @RequestMapping(value = "/calculate-dates/{fundId}")
  public ResponseEntity<List<Date>> getValuationHistoryDate(@PathVariable Long fundId) {
    return new ResponseEntity<>(fundPerformanceSimulator.getValuationHistoryDate(fundId),
        HttpStatus.OK);
  }

  /**** InvestorPortal ****/

  @GetMapping(value = "/inv-portal/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<ValuationHistoryDto>> getPortalValuationHistory(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundPerformanceSimulator.getValuationHistoryByFundId(fundId, page, itemPerPage, null),
        HttpStatus.OK);

  }

  @GetMapping(value = "/gpt-insight/funds/{fundId}")
  public ResponseEntity<String> generateGptValuationInsight(
      @PathVariable Long fundId,
      Principal principal) throws JsonProcessingException {
    return new ResponseEntity<>(
        fundValuationInsightService.generateFundValuationInsight(fundId, principal),
        HttpStatus.OK);
  }
}
