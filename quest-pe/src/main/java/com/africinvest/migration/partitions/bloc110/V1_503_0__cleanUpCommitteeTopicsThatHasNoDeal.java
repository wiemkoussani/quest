package com.africinvest.migration.partitions.bloc110;

import com.africinvest.erp.repository.committee.CommitteeFollowUpRepository;
import com.africinvest.erp.repository.committee.CommitteeTopicRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_503_0__cleanUpCommitteeTopicsThatHasNoDeal extends BaseJavaMigration {

  private final CommitteeTopicRepository committeeTopicRepository = SpringUtility.getBean(
      CommitteeTopicRepository.class);
  private final CommitteeFollowUpRepository committeeFollowUpRepository =
      SpringUtility.getBean(CommitteeFollowUpRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    committeeFollowUpRepository.deleteFollowUpsWithTopicHavingNoDeal();
    committeeTopicRepository.deleteTopicsWithNoDealAndNoFollowUps();
  }
}
