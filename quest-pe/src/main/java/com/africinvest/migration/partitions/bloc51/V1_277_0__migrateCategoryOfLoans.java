package com.africinvest.migration.partitions.bloc51;

import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;


public class V1_277_0__migrateCategoryOfLoans extends BaseJavaMigration {

  private final LoanRepository loanRepository = SpringUtility.getBean(
      LoanRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    loanRepository.updateCategory(LoanCategoryEnum.PORTFOLIO);
  }
}
