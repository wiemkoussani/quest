package com.africinvest.migration.partitions.bloc107;

import com.africinvest.erp.repository.committee.CommitteeTopicRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_490_0__committeeTopicsCleanUpRelatedToDeletedDealsOrWithNoSubject extends BaseJavaMigration {

  private final CommitteeTopicRepository committeeTopicRepository = SpringUtility.getBean(
      CommitteeTopicRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    committeeTopicRepository.deleteTopicsWithMissingDeal();
  }
}
