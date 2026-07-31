package com.africinvest.erp.controller.company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.CompanySummaryFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.views.CompanyView;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/summary")
public class CompanySummaryController {

  private final ICompanySummaryService companySummaryService;
  private final IComplianceRuleService ruleService;


  @PostMapping()
  public ResponseEntity<CompanySummaryDto> saveCompanySummary(
      @RequestBody CompanySummaryDto companySummaryDto)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {

    return new ResponseEntity<>(
        companySummaryService.saveCompanySummary(companySummaryDto), HttpStatus.OK);
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CompanyView>> getCompanySummaryList(
      @RequestParam(name = "companyCategory", required = false) String companyCategory,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "type", required = false, defaultValue = "") String type,
      @RequestBody CompanySummaryFilterDto filter,
      @RequestParam(name = "ruleId", required = false) long ruleId,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights
  ) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    ResponseEntity<ResultListWrapper<CompanyView>> result;
    if (ruleId != -1) {
      ResultListWrapper<CompanyView> resultListWrapper = ruleService.applyRulePageByIdWithConvertion(
          ruleId, pageRequest, applyAccessRights);
      result = new ResponseEntity<>(resultListWrapper, HttpStatus.OK);
    } else {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      result = new ResponseEntity<>(
          companySummaryService.getCompanySummaryList(companyCategory, type, filter, pageRequest, specificationConfig),
          HttpStatus.OK);
    }
    return result;
  }
}
