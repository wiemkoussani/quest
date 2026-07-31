package com.africinvest.erp.controller.financial;

import com.africinvest.erp.service.Financial.IFinancialStatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financial-statements")
public class FinancialStatementsController {

  private final IFinancialStatementService financialStatementService;


  @DeleteMapping(value = "/{statementId}")
  public void deleteFinancialStatement(@PathVariable Long statementId) {
    financialStatementService.deleteFinancialStatement(statementId);
  }

}
