package com.africinvest.erp.controller.company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.*;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import java.lang.reflect.InvocationTargetException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies")
public class CompanyController {

  private final ICompanyService companyService;
  private final ICompanyUpdateService companyUpdateService;
  private final ICompanyDynamicLinkService companyDynamicLinkService;

  private final IComplianceRuleService ruleService;


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CompanyGridDto>> getCompaniesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestParam(name = "ruleId", required = false) long ruleId) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    ResponseEntity<ResultListWrapper<CompanyGridDto>> result;
    if (ruleId != -1) {
      ResultListWrapper<CompanyGridDto> resultListWrapper = ruleService.applyRulePageByIdWithConvertion(
          ruleId, pageRequest, applyAccessRights);
      result = new ResponseEntity<>(resultListWrapper, HttpStatus.OK);
    } else {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      result = new ResponseEntity<>(companyService.getCompanyPage(pageRequest, specificationConfig),
          HttpStatus.OK);
    }

    return result;
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CompanyGridDto>> getAllCompaniesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestBody CompanyFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        companyService.getSuggestionsForMetricsMonitoring(filter, pageRequest), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CompanyDetailsDto> saveCompany(@RequestBody CompanyDto company) {
    return new ResponseEntity<>(companyService.saveCompany(company),
        HttpStatus.CREATED);

  }

  @PutMapping()
  public ResponseEntity<CompanyDetailsDto> updateCompany(@RequestBody CompanyDetailsDto company)
      throws AfricinvestEntitySummaryNotFoundException {
    return new ResponseEntity<>(companyUpdateService.updateCompany(company),
        HttpStatus.CREATED);

  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<CompanyDetailsDto> getCompany(@PathVariable Long id) {
    return new ResponseEntity<>(
          companyService.getCompany(id, null), HttpStatus.OK);

  }
    @GetMapping(value = "group-industry/{id}")
    public ResponseEntity<CompanyGroupIndustryDto> getCompanyGroupIndustry(@PathVariable Long id) {
        return new ResponseEntity<>(
                companyService.getCompanyGroupIndustry(id), HttpStatus.OK);
    }

  @GetMapping(value = "/{id}/revision/{revisionId}")
  public ResponseEntity<CompanyDetailsDto> getCompanyAtSpecificRevision(@PathVariable Long id,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
          companyService.getCompany(id, revisionId), HttpStatus.OK);

  }

  @GetMapping(value = "/name/{id}")
  public ResponseEntity<CompanyNameDto> getCompanyName(@PathVariable Long id) {
    return new ResponseEntity<>(
          companyService.getCompanyName(id), HttpStatus.OK);
  }


  /**
   * Set company keys date :RUN ONLY ONCE
   **/
  @GetMapping(value = "/key")
  public void setCompanyKeys()
      throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
    companyService.setCompanyKeyDate();
  }


  /*** remove company ***/
  @DeleteMapping(value = "/{companyId}")
  public void removeCompany(@PathVariable Long companyId) {
    companyService.remove(companyId);
  }


  @PostMapping(value = "/closing-date/{companyId}")
  public ResponseEntity<CompanyClosingDateDto> saveCompanyClosingDate(@PathVariable Long companyId,
      @RequestBody CompanyClosingDateDto companyClosingDateDto) {
    return new ResponseEntity<>(
        companyService.saveCompanyClosingDate(companyId, companyClosingDateDto), HttpStatus.OK);
  }

  @GetMapping(value = "/{id}/links")
  public ResponseEntity<Set<DynamicLinkDto>> getAllCompanyLinks(@PathVariable Long id)
      throws CompanyNotFoundException {
    return new ResponseEntity<>(companyDynamicLinkService.getCompanyLinks(id), HttpStatus.OK);
  }

  @GetMapping(value = "/type/{id}")
  public ResponseEntity<ParameterDto> getCompanyType(@PathVariable Long id){
    return new ResponseEntity<>(companyService.getCompanyType(id), HttpStatus.OK);
  }

  @PutMapping(value = "/{companyId}/currency")
  public ResponseEntity<CompanyDetailsDto> updateCompanyCurrency(@PathVariable Long companyId,
      @RequestBody CurrencyDto currency) {
    return new ResponseEntity<>(
        companyUpdateService.updateCompanyCurrency(companyId, currency), HttpStatus.OK);
  }
}

