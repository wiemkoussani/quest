package com.africinvest.migration.partitions.bloc23;

import com.africinvest.erp.repository.company.CompanyCustomIndicatorRepository;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_165_0__deleteCompanyCustomIndicator extends BaseJavaMigration {

  private final CompanyCustomIndicatorRepository repository = SpringUtility.getBean(
      CompanyCustomIndicatorRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    repository.deleteAll();
  }

}
