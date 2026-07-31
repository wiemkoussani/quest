package com.africinvest.migration.partitions.bloc55;

import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_292_0__UpdateDealStatus extends BaseJavaMigration {

  private final StatusRepository statusRepository = SpringUtility.getBean(
      StatusRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Status> statuses = new ArrayList<>();
    statusRepository.findAll().forEach(status -> {
      status.setDeletable(status.getRelatedConcreteStatus() == null);
      statuses.add(status);
    });
    statusRepository.saveAll(statuses);
  }
}
