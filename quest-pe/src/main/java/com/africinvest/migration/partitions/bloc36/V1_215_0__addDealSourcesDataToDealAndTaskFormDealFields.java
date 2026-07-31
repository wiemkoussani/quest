package com.africinvest.migration.partitions.bloc36;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_215_0__addDealSourcesDataToDealAndTaskFormDealFields extends BaseJavaMigration {


  private final DealRepository dealRepository = SpringUtility.getBean(
      DealRepository.class);
  private final DealSourceRepository dealSourceRepository = SpringUtility.getBean(
      DealSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Deal> deals = dealRepository.findAllDeals();
    for (Deal deal : deals) {
      if (deal.getSource() != null && deal.getDealSources().isEmpty()) {
        DealSource dealSource = new DealSource(deal.getSource(), deal.getSourceType());
        dealSource = dealSourceRepository.save(dealSource);
        deal.getDealSources().add(dealSource);
        dealRepository.save(deal);
      }
    }
  }
}
