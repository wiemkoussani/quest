package com.africinvest.migration.partitions.bloc4;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_47_0__setVisibilityKeyForPotentialFollowOnInvest extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields potentialFollowOnInvest = overviewFieldsRepository.findByLabel(
        "Potential Follow-on Invest.(In FCY)");
    potentialFollowOnInvest.setVisibilityKey("editDealCompanyOverview.potentialFollow-onInvest");
    overviewFieldsRepository.save(potentialFollowOnInvest);
  }
}
