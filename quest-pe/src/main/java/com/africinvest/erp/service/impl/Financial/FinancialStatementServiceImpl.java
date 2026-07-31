package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.domain.financial.FinancialStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.financial.FinancialStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Financial.IFinancialStatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancialStatementServiceImpl implements IFinancialStatementService {


  private final FinancialStatementRepository financialStatementRepository;

  private final FundRepository fundRepository;


  @Override
  public void deleteFinancialStatement(Long statementId) {
    //Audit related
    FinancialStatement financialStatement = financialStatementRepository.findById(statementId)
        .get();
    Fund fund = fundRepository.findById(financialStatement.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //end
    financialStatementRepository.deleteById(statementId);
  }


}
