package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fund.FundCompaniesMetricsDto;
import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.investor.InvestorPortalFundChartPerformanceDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundPerformance;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.DynamicLink.IFundDynamicLinkService;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;

import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds")
public class FundController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final IFundService fundService;

  private final IInvestorPortalService investorPortalService;

  private final IFundPerformanceService fundPerformanceService;

  private final IComplianceRuleService ruleService;

  private final IFundDynamicLinkService fundDynamicLinkService;


  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addFund')")
  public ResponseEntity<FundDto> saveFund(@RequestBody FundDto fundDto) {
    ResponseEntity<FundDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (fundDto != null) {
      responseEntity = new ResponseEntity<>(fundService.saveFund(fundDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PostMapping(value = "/user-fund-team-belong")
  public ResponseEntity<Set<AfricinvestEntityDto>> getFundsByUserFundTeamBelong(@RequestBody List<Long> userIds) {
    return new ResponseEntity<>(
        fundService.getFundsByAssignedUsers(userIds),
        HttpStatus.OK
    );
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<FundGridDto>> getFundPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestParam(name = "ruleId", required = false) long ruleId) {


    ResultListWrapper<FundGridDto> gridDtoList;
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage, Sort.by(Sort.Direction.DESC, "id"));

    if (ruleId == -1) {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
        gridDtoList=fundService.getFundPage(pageRequest, specificationConfig, calculationDate);

    } else {
      ResultListWrapper<Fund> objects = ruleService.applyRulePageByIdWithConvertion(ruleId,
          pageRequest, applyAccessRights);
      List<Fund> funds = objects.getResults().stream().toList();
        gridDtoList=fundService.calculateFundGrid(funds, objects.getCount(), null, true);

    }
      fundService.updateFundLatestRatios(gridDtoList,calculationDate);

      return new ResponseEntity<>(gridDtoList,
            HttpStatus.OK);
  }

  @GetMapping(value = "/{fundId}")
  public ResponseEntity<FundDto> getFundById(@PathVariable Long fundId) {
    return new ResponseEntity<>(fundService.getFundById(fundId, null),
        HttpStatus.OK);
  }



  @GetMapping(value = "/{fundId}/revision/{revisionId}")
  public ResponseEntity<FundDto> getFundAtSpecificRevision(@PathVariable Long fundId,
      @PathVariable Integer revisionId) {
    ResponseEntity<FundDto> responseEntity;
    responseEntity = new ResponseEntity<>(fundService.getFundById(fundId, revisionId),
        HttpStatus.OK);
    return responseEntity;
  }


  @DeleteMapping(value = "/{fundId}")
  @PreAuthorize(value = "hasPermission(#user,'removeFund')")
  public void deleteFund(@PathVariable Long fundId) {
    fundService.deleteFund(fundId);
  }


  @GetMapping(value = "/short-names")
  public ResponseEntity<List<FundNameDto>> getFundList() {

    return new ResponseEntity<>(fundService.getFundList(""),
        HttpStatus.OK);
  }


  @GetMapping(value = "/companies/{fundId}")
  public ResponseEntity<FundCompaniesMetricsDto> getFundCompaniesMetricsByFundId(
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


  @PostMapping(value = "/manual-task")
  public ResponseEntity<?> createDeleteManualTask(@RequestBody Long fundId) {
    try {
      fundService.createDeleteManualTask(fundId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping(value = "/{id}/links")
  public ResponseEntity<Set<DynamicLinkDto>> getAllFundLinks(@PathVariable Long id) {
    return new ResponseEntity<>(fundDynamicLinkService.getFundLinks(id), HttpStatus.OK);
  }

  @GetMapping(value = "/cut-off-date/{investorId}")
  public ResponseEntity<Date> getCuttOffDateByInvestor(@PathVariable Long investorId) {
    ResponseEntity<Date> responseEntity;
    responseEntity = new ResponseEntity<>(investorPortalService.getCutOffDate(investorId), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/performance/{investorId}")
  public ResponseEntity<ResultListWrapper<InvestorPortalFundPerformance>> getFundsSummaryByInvestor(@PathVariable Long investorId,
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
        fundPerformanceService.getFundsPerformanceByInvestor(page, date, itemPerPage, investorId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/performance/chart/{investorId}")
  public ResponseEntity<List<InvestorPortalFundChartPerformanceDto>> getFundsChartByInvestor(@PathVariable Long investorId,
      @RequestParam(name = "date", required = false) Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundPerformanceService.getInvestorPortalFundsChartPerformance(date, investorId), HttpStatus.OK);
  }

  @GetMapping(value = "/metrics/{investorId}")
  public ResponseEntity<InvestorMetrics> getMetricsByInvestor(@PathVariable Long investorId) {

    try {
      return new ResponseEntity<>(investorPortalService.getInvestorMetrics(investorId),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @GetMapping("{fundId}/summary")
  public ResponseEntity<AfricinvestEntityDto> getSummaryOfFund(@PathVariable Long fundId) {
    AfricinvestEntityDto fundSummary = fundService.getSummaryOfundById(fundId);
    if (fundSummary != null) {
      return new ResponseEntity<>(fundSummary, HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }
}
