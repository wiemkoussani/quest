package com.africinvest.migration.partitions.bloc56;

import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_296_0__migrateFeesProviders extends BaseJavaMigration {

  private final FeesRepository feesRepository = SpringUtility.getBean(
      FeesRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Fees> fees = feesRepository.findAll();
    fees.forEach(fee -> {
      fee.getProviders().add(fee.getProvider());
    });

  }
}