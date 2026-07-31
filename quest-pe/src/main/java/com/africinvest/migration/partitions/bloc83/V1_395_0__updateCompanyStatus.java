package com.africinvest.migration.partitions.bloc83;

import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_395_0__updateCompanyStatus extends BaseJavaMigration {

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService = SpringUtility.getBean(
      IDynamicDealLifeCycleService.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    dynamicDealLifeCycleService.updateCompanyStatusForAllCompanies();
  }


}
