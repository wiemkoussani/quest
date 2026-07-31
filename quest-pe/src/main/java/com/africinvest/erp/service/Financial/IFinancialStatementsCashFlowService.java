package com.africinvest.erp.service.Financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.CashflowsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IFinancialStatementsCashFlowService {

  CashflowsStatementDto saveCashflowsStatement(CashflowsStatementDto cashflowsStatementDto);

  ResultListWrapper<CashflowsStatementDto> getCashflowsStatementPage(
      FinancialStatementFilterDto filter,
      PageRequest pageRequest, SpecificationConfig specificationConfig, Integer revisionId);

  List<CashflowsStatementDto> getCashflowsStatementForModel(Long fundId);

  CashflowsStatementDto getCashflowsStatementRevision(Long entityId,
                                                      Integer revisionNumber);
}
