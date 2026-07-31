package com.africinvest.erp.controller.loans;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanFilterDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.dto.loan.LoanValuationDto;
import com.africinvest.erp.service.loan.ILoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/loans")
public class LoansController {

  private final ILoanService loanService;


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<LoanDto>> getPortfolioPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody LoanFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        loanService.getLoansPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<LoanDto> saveLoan(
      @RequestBody LoanSimulationVariationDto simulationDto) {
    return new ResponseEntity<>(loanService.saveLoan(simulationDto), HttpStatus.CREATED);
  }

  @PostMapping("/check/portions/change")
  public ResponseEntity<Boolean> checkLoanPortionsChanges(
          @RequestBody LoanSimulationVariationDto simulationDto) {
    return new ResponseEntity<>(loanService.checkLoanPortionsChanges(simulationDto), HttpStatus.CREATED);
  }


  @DeleteMapping(value = "/{loanId}")
  public void deleteLoan(@PathVariable Long loanId) {
    loanService.deleteLoan(loanId);
  }

  @GetMapping(value = "/companies/{companyId}")
  public ResponseEntity<ResultListWrapper<LoanDto>> getAllLoansByCompany(
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        loanService.getAllLoansByCompany(companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/valuation")
  public ResponseEntity<Double> valuateLoan(@RequestBody LoanValuationDto valuationDto) {
    return new ResponseEntity<>(loanService.valuateLoan(valuationDto), HttpStatus.OK);
  }


  @GetMapping(value = "/{loanId}")
  public ResponseEntity<LoanDto> getLoanById(@PathVariable Long loanId) {
    return new ResponseEntity<>(loanService.getLoanById(loanId), HttpStatus.OK);
  }

  @GetMapping(value = "/names")
  public ResponseEntity<List<String>> loanNames() {
    return new ResponseEntity<>(loanService.getLoanNames(), HttpStatus.OK);
  }


}
