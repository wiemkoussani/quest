package com.africinvest.migration.partitions.bloc107;

import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_489_0__resetCommitteeMeetingDealDeprecatedFIeld extends BaseJavaMigration {

  private final CommitteeMeetingRepository committeeMeetingRepository = SpringUtility.getBean(
      CommitteeMeetingRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    committeeMeetingRepository.resetRelatedDeals();
  }
}
