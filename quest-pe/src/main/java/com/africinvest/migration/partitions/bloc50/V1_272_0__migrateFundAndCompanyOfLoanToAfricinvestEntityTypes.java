package com.africinvest.migration.partitions.bloc50;

import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_272_0__migrateFundAndCompanyOfLoanToAfricinvestEntityTypes extends BaseJavaMigration {
  private final LoanRepository loanRepository = SpringUtility.getBean(
      LoanRepository.class
  );
  private final ReceivableRepository receivableRepository = SpringUtility.getBean(
      ReceivableRepository.class
  );

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    migrateLoans();
    migrateReceivables();
  }

  @Transactional
  public void migrateLoans() {
    List<Loan> loans = (List<Loan>) loanRepository.findAll();
    loans.forEach(this::updateLoan);
    loanRepository.saveAll(loans);
  }

  private void updateLoan(Loan loan) {
    if (loan != null) {
      loan.setLender(loan.getFund());
      loan.setBeneficiary(loan.getCompany());
    }
  }

  @Transactional
  public void migrateReceivables() {
    List<Receivable> receivables = (List<Receivable>) receivableRepository.findAll();
    receivables.forEach(this::updatePayableOrReceivable);
    receivableRepository.saveAll(receivables);
  }

  private void updatePayableOrReceivable(Receivable receivable) {
    if (receivable != null) {
      if (receivable.isPayable()) {
        updatePayable(receivable);
      } else {
        updateReceivable(receivable);
      }
    }
  }

  private void updatePayable(Receivable receivable) {
    receivable.setPayer(receivable.getFund());
    receivable.setBeneficiary(receivable.getCompany());
  }

  private void updateReceivable(Receivable receivable) {
    receivable.setPayer(receivable.getCompany());
    receivable.setBeneficiary(receivable.getFund());
  }
}
