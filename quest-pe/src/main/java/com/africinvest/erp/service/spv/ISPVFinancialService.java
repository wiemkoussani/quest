package com.africinvest.erp.service.spv;

import com.africinvest.erp.dto.spv.FinancialSPVDto;

import java.util.List;

public interface ISPVFinancialService {

  public FinancialSPVDto saveSpvFinancial(Long spvId, FinancialSPVDto dto);

  public FinancialSPVDto getSpvFinancial(Long id);

  public List<FinancialSPVDto> getFinancialsSpv(Long spvId, Integer revisionId);

  List<FinancialSPVDto> getDeletedFinancialsSpv(Long spvId, Integer revisionNumber);

  public void deleteFinancial(Long id);
}
