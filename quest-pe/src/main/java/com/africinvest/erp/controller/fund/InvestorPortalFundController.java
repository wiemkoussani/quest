package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.investor.InvestorPortalFundChartPerformanceDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundPerformance;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import com.africinvest.erp.service.exportExcelCSV.IInvestorPortalExportService;
import com.africinvest.erp.service.exportExcelCSV.portfolio.IPortfolioExportService;
import java.util.Date;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/inv-portal")
public class InvestorPortalFundController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final IInvestorPortalExportService investorPortalExportService;

  private final IInvestorPortalService investorPortalService;

  private final IFundPerformanceService fundPerformanceService;

  private final IFundService fundService;

  private final IPortfolioExportService portfolioExportService;


  /**** Investor Portal ****/

  @GetMapping(value = "/portfolio")
  public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getInvestorPortfolio(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          investorPortalService.getPortfolioByInvestor(page, date, fcy, itemPerPage),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return responseEntity;
  }

  @GetMapping(value = "/metrics")
  public ResponseEntity<InvestorMetrics> getPortalMetricsByInvestor() {

    try {
      return new ResponseEntity<>(investorPortalService.getInvestorMetrics(),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundNameDto>> getPortalFundsByInvestor() {
    ResponseEntity<ResultListWrapper<FundNameDto>> responseEntity;
    responseEntity = new ResponseEntity<>(
        investorPortalService.getFundsByInvestor(), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/performance")
  public ResponseEntity<ResultListWrapper<InvestorPortalFundPerformance>> getInvestorPortalFundsSummary(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundPerformanceService.getFundsPerformanceByInvestor(page, date, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/performance/chart")
  public ResponseEntity<List<InvestorPortalFundChartPerformanceDto>> getInvestorPortalFundsChart(
      @RequestParam(name = "date", required = false) Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundPerformanceService.getInvestorPortalFundsChartPerformance(date), HttpStatus.OK);
  }

  @GetMapping(value = "/list")
  public ResponseEntity<ResultListWrapper<FundGridDto>> getInvestorPortalFundsPerformance(
      @RequestParam(name = "date", required = false) Long calculationDate) {
    Date date = calculationDate == null ? new Date() : new Date(calculationDate);
    ResponseEntity<ResultListWrapper<FundGridDto>> responseEntity;
    responseEntity = new ResponseEntity<>(
        investorPortalService.getFundsListByInvestor(date), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/cut-off-date")
  public ResponseEntity<Date> getCuttOffDate() {
    ResponseEntity<Date> responseEntity;
    responseEntity = new ResponseEntity<>(investorPortalService.getCutOffDate(), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/parameters")
  public ResponseEntity<FundParametersDto> getPortalFundsParameters() {
    return new ResponseEntity<>(
        fundService.getFundParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/{fundId}")
  public ResponseEntity<FundCompaniesMetricsDto> getInvestorPortalDashboardMetrics(
      @PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }

    return new ResponseEntity<>(
            fundService.getFundCompaniesMetricsByFundId(fundId, date, fcy), HttpStatus.OK);
  }

  @GetMapping(value = "/{fundId}")
  public ResponseEntity<FundDto> getPortalFund(@PathVariable Long fundId) {
    ResponseEntity<FundDto> responseEntity;
    responseEntity = new ResponseEntity<>(fundService.getFundById(fundId, null),
        HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/performance/{fundId}")
  public ResponseEntity<FundGridDto> getInvestorPortalFundPerformance(@PathVariable Long fundId) {
    ResponseEntity<FundGridDto> responseEntity;
    responseEntity = new ResponseEntity<>(
        investorPortalService.getFundPerformance(fundId), HttpStatus.OK);
    return responseEntity;
  }

  @PostMapping(value = "/portfolios/filter")
  public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getFilteredInvestorPortfolios(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody DealPortfolioFilterDto filter) {
    ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> portfolios;
    try {
      portfolios = new ResponseEntity<>(
          fundPerformanceService.getFilteredInvestorDealPortfolio(page, new Date(calculationDate),
              filter, fcy, itemsPerPage), HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      portfolios = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return portfolios;
  }

  @PostMapping(value = "/portfolios/filter/export")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportInvestorFilteredPortfolios(
      HttpServletRequest request, HttpServletResponse response,
      @RequestBody PortfolioExportParamDto dateAndFcyAndFilter) {
    try {
      DocumentDto document = portfolioExportService.exportFiltredInvestorPortfolios(request,
          response, dateAndFcyAndFilter);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @PostMapping(value = "/investors/export")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportInvestorFunds(
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "calculationDate", required = false) Long calculationDate) {
    try {
      Date date;
      if (calculationDate == null) {
        date = new Date();
      } else {
        date = new Date(calculationDate);
      }
      DocumentDto document = investorPortalExportService.exportFundsByInvestor(searchTerm, date);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}