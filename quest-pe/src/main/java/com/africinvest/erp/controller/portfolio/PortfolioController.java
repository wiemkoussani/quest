package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyExitStarted;
import com.africinvest.erp.dto.dashboard.DashboardCompanyDto;
import com.africinvest.erp.dto.deal.DealGridDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.financial.FinancialAnalysisResultDto;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.service.Company.ICompanyExitStartedService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Financial.IFinancialService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Parameter.IDealParameterService;
import com.africinvest.erp.service.impactData.IImpactDataService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios")
public class PortfolioController {


  private final IDealService dealService;
  private final ICompanyService companyService;
  private final ICompanyExitStartedService companyExitStartedService;
  private final IFundCashflowService fundCashFlowService;
  private final IFinancialService financialService;
  private final IImpactDataService impactDataService;
  private final IDealParameterService dealParameterService;

  @GetMapping(value = "/watch-list-page")
  public ResponseEntity<ResultListWrapper<DealGridDto>> getWatchListPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(dealService.getWatchListPage(pageRequest, specificationConfig),
        HttpStatus.OK);
  }


  @GetMapping(value = "/impacts")
  public ResponseEntity<ResultListWrapper<ImpactDataDto>> getImpactData(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortParam", required = false, defaultValue = "creationDate") String sortParam) {
    return new ResponseEntity<>(
        impactDataService.getImpactData(page, itemPerPage, sortParam), HttpStatus.OK);
  }

  @GetMapping(value = "/exit-started-page")
  public ResponseEntity<ResultListWrapper<CompanyExitStarted>> getExitStartedPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        companyExitStartedService.getExitStartedPage(pageRequest, specificationConfig), HttpStatus.OK);

  }

  @GetMapping(value = "/financials-parameters")
  public ResponseEntity<FinancialPortfilioParameters> getPortfolioParameters() {
    return new ResponseEntity<>(
        dealParameterService.getPortfolioParameters(), HttpStatus.OK);
  }

  @PostMapping(value = "/financials")
  public ResponseEntity<List<FinancialAnalysisResultDto>> getFinancials(
      @RequestBody FinancialAnalysis analysis) {
    return new ResponseEntity<>(
        financialService.getFinancialAnalysis(analysis),
        HttpStatus.OK);
  }


  @GetMapping(value = "/validation/fund/{fundId}/company/{companyId}")
  public ResponseEntity<Map<String, Boolean>> fundAndCompanyValidation(@PathVariable Long fundId,
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        fundCashFlowService.fundAndCompanyValidation(fundId, companyId), HttpStatus.OK);
  }


  @GetMapping(value = "/dashboard-company")
  public ResponseEntity<ResultListWrapper<DashboardCompanyDto>> getDashboardCompanies(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "param", required = false, defaultValue = "3") int param) {
    return new ResponseEntity<>(companyService.getDashboardCompany(page, itemPerPage, param),
        HttpStatus.OK);
  }


}
