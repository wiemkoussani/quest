package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.CrossFormulaDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;
import com.africinvest.erp.service.Deliverables.ITemplateCrossFormulaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates/cross-formula")
public class TemplateCrossFormulaController {

  private final ITemplateCrossFormulaService templateCrossFormulaService;


  @PostMapping()
  public ResponseEntity<CrossFormulaDto> saveCrossFormula(
      @RequestBody CrossFormulaDto crossFormulaReq) {
    return new ResponseEntity<>(templateCrossFormulaService.saveCrossFormula(crossFormulaReq),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<CrossFormulaDto> saveCrossFormula(@PathVariable Long id) {
    return new ResponseEntity<>(templateCrossFormulaService.getCrossFormulaById(id),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Boolean> deleteCrossFormula(@PathVariable Long id) {
    return new ResponseEntity<>(templateCrossFormulaService.deleteCrossFormulaById(id), HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CrossFormulaDto>> getCrossFormulaPage(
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
        templateCrossFormulaService.getCrossFormulaPage(pageRequest, specificationConfig), HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<List<CrossFormulaDto>> getCrossFormulaList(
  ) {
    return new ResponseEntity<>(
        templateCrossFormulaService.getCrossFormulaList(), HttpStatus.OK);
  }


  @PostMapping(value = "/identifiers")
  public ResponseEntity<CrossFormulaDto> getCrossFormulaByIdentifier(
      @RequestBody String identifier) {
    return new ResponseEntity<>(
        this.templateCrossFormulaService.getCrossFormulaByIdentifier(identifier),
        HttpStatus.OK);
  }

  @PostMapping(value = "/identifiers/values")
  public ResponseEntity<CrossFormulaValueDto> getCrossFormulaValueByIdentifier(
      @RequestBody CrossFormulaValueReqDto req) {
    return new ResponseEntity<>(
        this.templateCrossFormulaService.getCrossFormulaValueByIdentifier(req),
        HttpStatus.OK);
  }
}
