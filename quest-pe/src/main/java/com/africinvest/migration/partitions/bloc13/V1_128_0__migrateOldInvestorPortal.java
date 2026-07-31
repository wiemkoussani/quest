package com.africinvest.migration.partitions.bloc13;

import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_128_0__migrateOldInvestorPortal extends BaseJavaMigration {


  private final InvestorPortalUserRepository investorPortalUserRepository = SpringUtility.getBean(
      InvestorPortalUserRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    investorPortalUserRepository.findAll().stream().forEach(
        investorPortalUser -> investorPortalUser.getInvestors()
            .add(investorPortalUser.getInvestor()));
  }
}
