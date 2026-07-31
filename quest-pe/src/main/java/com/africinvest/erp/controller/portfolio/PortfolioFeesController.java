package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.FeesDto;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.commons.FeesTotalIndicators;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IFeesService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/fees")
public class PortfolioFeesController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IFeesService feesService;

  @PostMapping(value = "/page/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FeesDto>> getFeesPage(
      @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FeesFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        feesService.getFeesPage(filter, pageRequest, specificationConfig, revisionId),
        HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FeesDto>> getFeesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        feesService.getFeesPage(page, itemPerPage),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<FeesDto> saveFees(@RequestBody FeesDto fees) {
    ResponseEntity<FeesDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(feesService.savePortfolioFees(fees),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<FeesDto>> getFilteredFees(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody FeesFilterDto filter) {
    return new ResponseEntity<>(
        feesService.getFilteredFees(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{feesId}")
  public void deleteFees(@PathVariable Long feesId) {
    feesService.deleteFees(feesId);
  }

  @PostMapping(value = "/summary")
  public ResponseEntity<FeesTotalIndicators> getFeesTotalSummary(
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FeesFilterDto filter) {

    SpecificationConfig specificationConfig = new SpecificationConfig(
        "creationDate",
        "DESC",
        "",
        searchTerm
    );

    return new ResponseEntity<>(
        feesService.getFeesTotalIndicators(filter, specificationConfig),
        HttpStatus.OK
    );
  }
}
