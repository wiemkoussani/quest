package com.africinvest.migration.partitions.bloc72;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.task.TaskFormDealFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_353_0__changeDealOwnerToMultiple extends BaseJavaMigration {


  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final TaskFormDealFieldsRepository taskFormDealFieldsRepository = SpringUtility.getBean(
      TaskFormDealFieldsRepository.class);

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    dealRepository.findAll().forEach(deal -> {
      if (deal.getDealOwner() != null) {
        deal.getDealOwners().add(deal.getDealOwner());
      }
    });

    taskFormDealFieldsRepository.findAll().forEach(task -> {
      if (task.getDealOwner() != null) {
        task.getDealOwners().add(task.getDealOwner());
      }
    });

    OverviewFields overviewFields = overviewFieldsRepository.findByLabel("Deal Owner");
    if (overviewFields != null) {
      overviewFields.setLabel("Deal Owners");
    }

  }
}
