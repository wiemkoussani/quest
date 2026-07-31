package com.africinvest.migration.partitions.bloc1_5;

import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_15_0__alertRelatedToMigration extends BaseJavaMigration {

  private final AlertRepository alertRepository = SpringUtility.getBean(AlertRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Alert> alerts = alertRepository.findAll();
    alerts.stream().forEach(alert -> {
      alert.getRelatedTo().add(alert.getCompany());
      alert.getRelatedTo().add(alert.getFund());
      alert.setMigrationDate(new Date());
      alert.setCompany(null);
      alert.setFund(null);
    });
  }
}
