package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.dto.esg.ESGActionPlanParametersDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.ESG.IESGActionPlanService;
import com.africinvest.erp.service.ESG.IESGService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/action-plans")
public class PortfolioESGActionPlanController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IESGActionPlanService esgActionPlanService;
  private final IESGService esgService;

  @GetMapping()
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getActionPlans(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortParam", required = false, defaultValue = "plannedStartDate") String sortParam) {
    return new ResponseEntity<>(
        esgActionPlanService.getActionPlans(page, itemPerPage, sortParam), HttpStatus.OK);
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getActionPlanPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ESGActionPlanFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        esgActionPlanService.getActionPlanPage(filter, pageRequest, specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getActionPlanPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody ESGActionPlanFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        esgActionPlanService.getActionPlanPage(filter, pageRequest, null, revisionId),
        HttpStatus.OK);
  }

  //update Finding for all Companies
  @GetMapping(value = "/finding")
  public void updateFinding() {
    esgActionPlanService.updateFinding();
  }

  @DeleteMapping(value = "/{actionPlanId}")
  public void deleteActionPlan(@PathVariable Long actionPlanId) {
    esgActionPlanService.deleteActionPlan(actionPlanId);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getFilteredESGActionPlan(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody ESGActionPlanFilterDto filter) {
    return new ResponseEntity<>(
        esgActionPlanService.getFilteredESGActionPlan(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/parameters")
  public ResponseEntity<ESGActionPlanParametersDto> getESGActionPlanParameters() {
    return new ResponseEntity<>(
        esgActionPlanService.getActionPlanParameters(),
        HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addActionPlan')")
  public ResponseEntity<ESGActionPlanDto> saveActionPlan(@RequestBody ESGActionPlanDto actionPlan) {
    ResponseEntity<ESGActionPlanDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(
          esgService.savePortfolioESGActionPlan(actionPlan),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }


}
