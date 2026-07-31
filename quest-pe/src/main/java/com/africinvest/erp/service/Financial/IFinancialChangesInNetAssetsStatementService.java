package com.africinvest.erp.service.Financial;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financial.ChangesInNetAssetsStatementDto;
import com.africinvest.erp.dto.financial.FinancialStatementFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IFinancialChangesInNetAssetsStatementService {

  ChangesInNetAssetsStatementDto saveChangesInNetAssetsStatement(
      ChangesInNetAssetsStatementDto changesInNetAssetsStatementDto);

  ResultListWrapper<ChangesInNetAssetsStatementDto> getChangesInNetAssetsStatementPage(
      FinancialStatementFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Integer revisionId);

  List<ChangesInNetAssetsStatementDto> getChangesInNetAssetsStatementForModel(Long fundId);

  ChangesInNetAssetsStatementDto getChangesInNetAssetsStatementRevision(Long entityId,
                                                                        Integer revisionNumber);
}
