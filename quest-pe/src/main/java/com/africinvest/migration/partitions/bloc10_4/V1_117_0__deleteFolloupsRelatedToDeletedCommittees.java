package com.africinvest.migration.partitions.bloc10_4;

import com.africinvest.erp.repository.committee.CommitteeFollowUpRepository;
import com.africinvest.erp.service.committee.ICommitteeFollowUpService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_117_0__deleteFolloupsRelatedToDeletedCommittees extends BaseJavaMigration {

  private final CommitteeFollowUpRepository committeeFollowUpRepository = SpringUtility.getBean(
      CommitteeFollowUpRepository.class);
  private ICommitteeFollowUpService committeeFollowUpService = SpringUtility.getBean(
      ICommitteeFollowUpService.class);

  @Override
  public void migrate(Context context) throws Exception {
    committeeFollowUpRepository.findAll().forEach(
        committeeFollowUp -> {
          if (committeeFollowUp.getCommittee() == null) {
            committeeFollowUpService.deleteFollowUp(committeeFollowUp.getId());
          }
        }
    );

  }
}
