package com.africinvest.erp.controller.financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.CashflowsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import com.africinvest.erp.service.Financial.IFinancialStatementsCashFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financial-statements/cashflows")
public class FinancialStatementsCashFlowController {

  private final IFinancialStatementsCashFlowService financialStatementCashFlowService;


  @PostMapping(value = "")
  public ResponseEntity<CashflowsStatementDto> saveCashflowsStatement(
      @RequestBody CashflowsStatementDto cashflowsStatementDto) {
    ResponseEntity<CashflowsStatementDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (cashflowsStatementDto != null) {
      responseEntity = new ResponseEntity<>(
          financialStatementCashFlowService.saveCashflowsStatement(cashflowsStatementDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CashflowsStatementDto>> getCashFlowsStatementPage(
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
        financialStatementCashFlowService.getCashflowsStatementPage(filter, pageRequest,
            specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<CashflowsStatementDto>> getCashFlowsStatementPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody FinancialStatementFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        financialStatementCashFlowService.getCashflowsStatementPage(filter, pageRequest,
            null, revisionId),
        HttpStatus.OK);
  }

}
