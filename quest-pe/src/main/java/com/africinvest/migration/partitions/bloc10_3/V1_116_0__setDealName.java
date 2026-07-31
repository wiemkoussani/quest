package com.africinvest.migration.partitions.bloc10_3;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_116_0__setDealName extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(
      DealRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Deal> deals = dealRepository.findAll();
    deals.stream().forEach(deal -> deal.setCompany(deal.getCompany()));
    dealRepository.saveAll(deals);
  }
}
