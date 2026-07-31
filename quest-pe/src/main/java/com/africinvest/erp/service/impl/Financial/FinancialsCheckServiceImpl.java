package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.service.Financial.IFinancialsCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialsCheckServiceImpl implements IFinancialsCheckService {

  private final FinancialRepository financialRepo;

  @Override
  @Transactional
  public boolean checkFinancialExistence(Long dealId, Long financialSectorId, Integer year) {
    return financialRepo.countFinancialByDealCompanyAndFinancialSectorIdAndYear(dealId,
        financialSectorId,
        year) > 0;
  }

  @Override
  @Transactional
  public boolean checkFinancialExistenceByCompany(Long companyId, Long financialSectorId,
      Integer year) {
    return financialRepo.countFinancialByCompanyAndFinancialSectorIdAndYear(companyId,
        financialSectorId, year) > 0;
  }
}
