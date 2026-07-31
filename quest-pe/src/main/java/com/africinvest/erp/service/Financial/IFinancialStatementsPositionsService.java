package com.africinvest.erp.service.Financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.FinancialPositionStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IFinancialStatementsPositionsService {
  FinancialPositionStatementDto saveFinancialPositionStatement(
      FinancialPositionStatementDto financialPositionStatementDto);

  ResultListWrapper<FinancialPositionStatementDto> getFinancialPositionStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId);

  List<FinancialPositionStatementDto> getFinancialPositionStatementForModel(
          Long fundId);

  FinancialPositionStatementDto getFinancialPositionStatementRevision(Long entityId,
                                                                      Integer revisionNumber);
}
