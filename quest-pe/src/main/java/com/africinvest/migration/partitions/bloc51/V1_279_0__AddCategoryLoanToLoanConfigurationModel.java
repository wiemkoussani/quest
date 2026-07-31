package com.africinvest.migration.partitions.bloc51;

import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.loan.LoanConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_279_0__AddCategoryLoanToLoanConfigurationModel extends BaseJavaMigration {

  private final LoanConfigurationRepository loanConfigurationRepository = SpringUtility.getBean(
      LoanConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    loanConfigurationRepository.updateCategory(LoanCategoryEnum.PORTFOLIO);
  }
}
