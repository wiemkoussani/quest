package com.africinvest.erp.controller.financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.ChangesInNetAssetsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.service.Financial.IFinancialChangesInNetAssetsStatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financial-statements/changes-in-net-assets")
public class FinancialChangesInNetAssetsStatementController {

  private final IFinancialChangesInNetAssetsStatementService financialChangesInNetAssetsStatementStatementService;


  @PostMapping()
  public ResponseEntity<ChangesInNetAssetsStatementDto> saveChangesInNetAssetsStatement(
      @RequestBody ChangesInNetAssetsStatementDto changesInNetAssetsStatementDto) {
    ResponseEntity<ChangesInNetAssetsStatementDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (changesInNetAssetsStatementDto != null) {
      responseEntity = new ResponseEntity<>(
          financialChangesInNetAssetsStatementStatementService.saveChangesInNetAssetsStatement(changesInNetAssetsStatementDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ChangesInNetAssetsStatementDto>> getChangesInNetAssetsStatementPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "issueDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FinancialStatementFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        financialChangesInNetAssetsStatementStatementService.getChangesInNetAssetsStatementPage(filter, pageRequest,
            specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<ChangesInNetAssetsStatementDto>> getChangesInNetAssetsStatementPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody FinancialStatementFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        financialChangesInNetAssetsStatementStatementService.getChangesInNetAssetsStatementPage(filter, pageRequest,
            null, revisionId),
        HttpStatus.OK);
  }
}
