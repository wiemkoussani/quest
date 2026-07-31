package com.africinvest.erp.controller.deal;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.checklist.CheckListDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.dto.fund.FundCashflowGridDto;
import com.africinvest.erp.enumerations.DealViewVisibility;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.*;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deals")
@RequiredArgsConstructor
public class DealController {

  private final IDealService dealService;
  private final ICompanyDealService companyDealService;
  private final IDealCheckListsService dealCheckListsService;
  private final IDealValidationService dealValidationService;
  private final IManualTaskService manualTaskService;
  private final IFundCashflowService fundCashflowService;
  private final IDealAiInsightService dealAiInsightService;



  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<DealViewDto>> getDealsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "dealType", required = false, defaultValue = "all") String dealType,
      @RequestParam(name = "displayedFollowOn", required = false, defaultValue = "false") String displayedFollowOn,
      @RequestBody DealFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);

    return dealService.getDealPage(sortField, order, groupByField, searchTerm, dealType,
        displayedFollowOn, filter, pageRequest);
  }


  @GetMapping(value = "/fund/{fundId}/company/{companyId}")
  public ResponseEntity<List<FundCashflowGridDto>> getFundCashflowByFundIdAndCompanyId(
      @PathVariable Long fundId, @PathVariable Long companyId) {
    return new ResponseEntity<>(
        fundCashflowService.getDealInvestementsAndCashflows(fundId, companyId), HttpStatus.OK);

  }

  @GetMapping(value = "/{dealId}/company-name")
  public ResponseEntity<CompanyNameDto> getDealCompany(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(companyDealService.getDealCompanyNameDto(dealId), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/checklists")
  public ResponseEntity<List<CheckListDto>> getDealCheckLists(@PathVariable Long dealId) {
    return new ResponseEntity<>(dealCheckListsService.getDealCheckLists(dealId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/history/{dealId}")
  public ResponseEntity<DealHistoryDto> getDealHistory(@PathVariable Long dealId) {
    try {
      ResponseEntity<DealHistoryDto> dealHistory;
      dealHistory = new ResponseEntity<>(dealService.getDealHistory(dealId),
          HttpStatus.OK);
      return dealHistory;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @DeleteMapping(value = "/{dealId}")
  @PreAuthorize(value = "hasPermission(#user,'removeDeal')")
  public void deleteDeal(@PathVariable Long dealId) {
    dealService.deleteDeal(dealId);
  }

  @PostMapping(value = "/delete-manual-tasks")
  public ResponseEntity<?> createDeleteManualTask(@RequestBody Long dealId) {
    try {
      manualTaskService.createDeleteManualTask(dealId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/delete-document-manual-tasks")
  public ResponseEntity<?> createDeleteDocumentManualTask(@RequestBody Long documentId) {
    try {
      manualTaskService.createDeleteDocumentManualTask(documentId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/deal-view-visibility")
  Map<String, DealViewVisibility> dealViewVisibility(@RequestBody Long dealId) {
    Map<String, DealViewVisibility> map = new HashMap<>();
    map.put("visibility", dealValidationService.checkDealViewVisibility(dealId));
    return map;
  }

  @GetMapping(value = "/metric-info/{dealId}")
  ResponseEntity<DealMetricInfoDto> dealMetricInfo(@PathVariable Long dealId) {
    return new ResponseEntity<>(dealService.getDealMetricInfo(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/active")
  public ResponseEntity<List<DealSnapshotDto>> getActiveDeals(
      @RequestParam(name = "dealType", required = false, defaultValue = "active") String dealType,
      @RequestParam(name = "displayedFollowOn", required = false, defaultValue = "false") String displayedFollowOn,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm

  ) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        dealService.findAllActiveDealsSnapshot(dealType, displayedFollowOn, specificationConfig),
        HttpStatus.OK);
  }

  @GetMapping("{id}/company/")
  public ResponseEntity<Long> getCompanyId(@PathVariable Long id) {
    Long company = this.companyDealService.getDealCompanyId(id);
    if (company != null) {
      return new ResponseEntity<>(company, HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  @GetMapping("{dealId}/fund/")
  public ResponseEntity<Long> getFundId(@PathVariable Long dealId) {
    Long fundId = this.dealService.getDealFundId(dealId);
    if (fundId != null) {
      return new ResponseEntity<>(fundId, HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  /**
   * Returns the AI-generated analysis for a specific deal.
   *
   * @param dealId   the ID of the deal
   * @param principal the currently authenticated user
   * @return the AI insight as a DTO
   */
  @GetMapping(value = "/{dealId}/ai-insight")
  public ResponseEntity<AiInsightDTO> getDealAiInsight(
          @PathVariable Long dealId,
          Principal principal
  ) {
    return ResponseEntity.ok(dealAiInsightService.analyseDeal(dealId, principal));
  }
}
