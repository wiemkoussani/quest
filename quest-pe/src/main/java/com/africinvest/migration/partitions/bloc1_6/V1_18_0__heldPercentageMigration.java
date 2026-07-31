package com.africinvest.migration.partitions.bloc1_6;

import com.africinvest.erp.domain.deal.HeldHistory;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.HeldHistoryRepository;
import com.africinvest.migration.SpringUtility;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_18_0__heldPercentageMigration extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final HeldHistoryRepository heldHistoryRepository = SpringUtility.getBean(
      HeldHistoryRepository.class);


  @Override
  //
  public void migrate(Context context) throws Exception {
    List<HeldHistory> heldHistoryList = new ArrayList<>();
    dealRepository.findAll().forEach(deal -> {
      heldHistoryList.add(new HeldHistory(deal.getHeld(), LocalDate.of(2022, 6, 30), deal));
    });
    heldHistoryRepository.saveAll(heldHistoryList);
  }
}
