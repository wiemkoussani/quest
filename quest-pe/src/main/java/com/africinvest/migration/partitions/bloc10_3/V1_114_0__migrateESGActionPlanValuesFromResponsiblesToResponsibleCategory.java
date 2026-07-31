package com.africinvest.migration.partitions.bloc10_3;

import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_114_0__migrateESGActionPlanValuesFromResponsiblesToResponsibleCategory extends
    BaseJavaMigration {

  private final ESGActionPlanRepository actionPlanRepository =
      SpringUtility.getBean(ESGActionPlanRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<ESGActionPlan> all = (List<ESGActionPlan>) actionPlanRepository.findAll();

    all.forEach(actionPlan -> {
      if (actionPlan.getResponsibles().size() > 0) {
        actionPlan.setResponsibleCategory(actionPlan.getResponsibles().get(0));
        actionPlan.getResponsibles().clear();
      }
    });
  }
}
