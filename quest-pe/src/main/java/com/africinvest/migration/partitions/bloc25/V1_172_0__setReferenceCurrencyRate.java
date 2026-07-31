package com.africinvest.migration.partitions.bloc25;


import com.africinvest.erp.repository.parameter.ForexRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;


public class V1_172_0__setReferenceCurrencyRate extends BaseJavaMigration {

  private final ForexRepository forexRepository = SpringUtility.getBean(
      ForexRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    forexRepository.findByActiveTrueOrderBySortRankAsc().stream()
        .forEach(forex -> forex.getRates().stream()
            .filter(rates -> rates.getCurrency().getId().equals(forex.getCurrency().getId()))
            .forEach(rates -> rates.setRate(1))
        );
  }
}