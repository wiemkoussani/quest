package com.africinvest.migration.partitions.bloc32;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class V1_203_0__migrateSourceNameAndTypeToDealSources extends BaseJavaMigration {


  private final DealRepository dealRepository = SpringUtility.getBean(
      DealRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    List<DealSource> dealSourceList = new ArrayList<>();
    List<Deal> deals = dealRepository.findAll();

    for (Deal deal : deals) {
      if (deal.getSource() == null) {
        continue;
      }

      if (deal.getDealSources() == null) {
        deal.setDealSources(new HashSet<>());
      }

      DealSource dealSource = new DealSource();
      dealSource.setSourceType(deal.getSourceType());
      dealSource.setSource(deal.getSource());
      deal.getDealSources().add(dealSource);
    }

  }

}
