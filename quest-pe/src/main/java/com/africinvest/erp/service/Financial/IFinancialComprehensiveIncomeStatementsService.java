package com.africinvest.erp.service.Financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.ComprehensiveIncomeStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IFinancialComprehensiveIncomeStatementsService {

  List<ComprehensiveIncomeStatementDto> getComprehensiveIncomeStatementForModel(Long fundId);

  ComprehensiveIncomeStatementDto saveComprehensiveIncomeStatement(
      ComprehensiveIncomeStatementDto comprehensiveIncomeStatementDto);

  ResultListWrapper<ComprehensiveIncomeStatementDto> getComprehensiveIncomeStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId);

  ComprehensiveIncomeStatementDto getComprehensiveIncomeStatementRevision(Long entityId,
                                                                          Integer revisionNumber);
}
