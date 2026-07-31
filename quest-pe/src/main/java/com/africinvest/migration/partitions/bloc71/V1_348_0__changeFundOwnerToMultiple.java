package com.africinvest.migration.partitions.bloc71;

import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_348_0__changeFundOwnerToMultiple extends BaseJavaMigration {


  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    fundRepository.findAll().forEach(fund -> {
      if (fund.getFundOwner() != null) {
        fund.getFundOwners().add(fund.getFundOwner());
      }
    });
  }
}
