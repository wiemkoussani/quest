package com.africinvest.migration.partitions.bloc59;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_304_0__addDealToLoan extends BaseJavaMigration {

  private final LoanRepository loanRepository = SpringUtility.getBean(LoanRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Loan> loansList = loanRepository.findAll();
    for (Loan loan : loansList) {
      if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO) && loan.getBeneficiary() != null && loan.getLender() != null) {
        Deal deal = dealRepository.findDealByFundIdAndCompanyId(loan.getLender().getId(), loan.getBeneficiary().getId());
        if (deal != null) {
          loan.setDeal(deal);
        }
        loanRepository.save(loan);
      }
    }
  }

}
