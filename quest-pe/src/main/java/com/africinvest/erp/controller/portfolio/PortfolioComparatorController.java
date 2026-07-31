package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.comparator.ComparatorParametersDto;
import com.africinvest.erp.dto.comparator.PortalComparatorConfigurationNameDto;
import com.africinvest.erp.dto.comparator.PortalComparatorParameterDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.service.Financial.IComparatorParametersService;
import com.africinvest.erp.service.portfolio.IPortfolioPortalService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/comparator")
public class PortfolioComparatorController {

  private final IComparatorParametersService comparatorParametersService;
  private final IPortfolioPortalService portfolioPortalService;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @GetMapping(value = "/parameters")
  public ResponseEntity<ResultListWrapper<ComparatorParametersDto>> findAllComparatorParameters(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        comparatorParametersService.findAllComparatorParameters(page, itemPerPage), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ComparatorParametersDto> saveComparatorParameters(
      @RequestBody ComparatorParametersDto financialPortfolioParameters) {
    ResponseEntity<ComparatorParametersDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (financialPortfolioParameters != null) {
      responseEntity = new ResponseEntity<>(
          comparatorParametersService.saveComparatorParameters(financialPortfolioParameters),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{comparatorId}")
  public ResponseEntity<ComparatorParametersDto> getComparatorParameters(
      @PathVariable Long comparatorId) {
    ResponseEntity<ComparatorParametersDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (comparatorId != null) {
        responseEntity = new ResponseEntity<>(
            comparatorParametersService.findComparatorParametersById(comparatorId), HttpStatus.OK);
      }
    } catch (ResultNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }


  @GetMapping(value = "/financial-parameters")
  public ResponseEntity<FinancialPortfilioParameters> getFinancialComparatorParameters() {
    return new ResponseEntity<>(
        comparatorParametersService.getFinancialComparatorParameters(), HttpStatus.OK);
  }

  @PostMapping(value = "/portal-configs")
  public ResponseEntity<PortalComparatorParameterDto> saveComparatorParameters(
      @RequestBody PortalComparatorParameterDto comparatorConfiguration) {
    return new ResponseEntity<>(
        comparatorParametersService.saveComparatorParameters(comparatorConfiguration),
        HttpStatus.OK);
  }


  @GetMapping(value = "/financial-configs")
  public ResponseEntity<List<PortalComparatorConfigurationNameDto>> getAllFinancialConfigurations() {
    return new ResponseEntity<>(
        comparatorParametersService.getAllFinancialConfigs(), HttpStatus.OK);
  }

  @GetMapping(value = "/impact-data-configs")
  public ResponseEntity<List<PortalComparatorConfigurationNameDto>> getAllImpactDataConfigurations() {
    return new ResponseEntity<>(
        comparatorParametersService.getAllImpactDataConfigs(), HttpStatus.OK);
  }


  @GetMapping(value = "/configurations/{configId}")
  public ResponseEntity<PortalComparatorParameterDto> getComparatorConfigurationById(
      @PathVariable Long configId) {
    ResponseEntity<PortalComparatorParameterDto> responseEntity =
        new ResponseEntity<>(
            HttpStatus.BAD_REQUEST);
    try {
      if (configId != null) {
        responseEntity = new ResponseEntity<>(
            comparatorParametersService.findComparatorConfigurationById(configId), HttpStatus.OK);
      }
    } catch (ResultNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  /**** InvestorPortal ****/


  @GetMapping(value = "/inv-portal/financial-parameters")
  public ResponseEntity<FinancialPortfilioParameters> getPortalFinancialComparatorParameters() {
    return new ResponseEntity<>(
        comparatorParametersService.getPortalFinancialComparatorParameters(), HttpStatus.OK);
  }

  @PostMapping(value = "/inv-portal/portal-configs")
  public ResponseEntity<PortalComparatorParameterDto> savePortalComparatorParameters(
      @RequestBody PortalComparatorParameterDto comparatorConfiguration) {
    return new ResponseEntity<>(
        comparatorParametersService.savePortalComparatorParameters(comparatorConfiguration),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/all-financial-configs")
  public ResponseEntity<List<PortalComparatorConfigurationNameDto>> getAllPortalFinancialConfigurations() {
    return new ResponseEntity<>(
        comparatorParametersService.getAllPortalFinancialConfigs(), HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/impact-data-configs")
  public ResponseEntity<List<PortalComparatorConfigurationNameDto>> getAllPortalImpactDataConfigurations() {
    return new ResponseEntity<>(
        comparatorParametersService.getAllPortalImpactDataConfigs(), HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/configuration/{configId}")
  public ResponseEntity<PortalComparatorParameterDto> getPortalComparatorConfigurationById(
      @PathVariable Long configId) {
    ResponseEntity<PortalComparatorParameterDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (configId != null) {
        responseEntity = new ResponseEntity<>(
            comparatorParametersService.findComparatorConfigurationById(configId), HttpStatus.OK);
      }
    } catch (ResultNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }


  @PostMapping(value = "/financial-companies")
  public ResponseEntity<List<CompanyNameDto>> getFinancialComparatorCompanies(
      @RequestBody FinancialAnalysis analysis) {
    return new ResponseEntity<>(
        portfolioPortalService.getFinancialComparatorCompanies(analysis), HttpStatus.OK);
  }


  @PostMapping(value = "/inv-portal/financial-companies")
  public ResponseEntity<List<CompanyNameDto>> getPortalFinancialComparatorCompanies(
      @RequestBody FinancialAnalysis analysis) {
    return new ResponseEntity<>(
        portfolioPortalService.getPortalFinancialComparatorCompanies(analysis), HttpStatus.OK);
  }


}
