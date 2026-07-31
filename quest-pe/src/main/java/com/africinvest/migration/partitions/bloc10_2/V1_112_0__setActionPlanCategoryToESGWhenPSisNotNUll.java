package com.africinvest.migration.partitions.bloc10_2;

import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.repository.esg.ActionPlanCategoryParameterRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_112_0__setActionPlanCategoryToESGWhenPSisNotNUll extends BaseJavaMigration {

  private final ESGActionPlanRepository actionPlanRepository =
      SpringUtility.getBean(ESGActionPlanRepository.class);

  private final ActionPlanCategoryParameterRepository planCategoryParameterRepository =
      SpringUtility.getBean(ActionPlanCategoryParameterRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<ActionPlanCategoryParameter> esgActionPlanCategory =
        planCategoryParameterRepository.findByActionPlanCategoryEnum(ActionPlanCategoryEnum.ESG);

    int size = esgActionPlanCategory.size();
    if (size > 0) {
      List<ESGActionPlan> allPlans = (ArrayList<ESGActionPlan>) actionPlanRepository.findAll();

      allPlans.forEach(plan -> {
        if (plan.getStandardPerformance() != null && plan.getActionPlanCategory() == null) {
          plan.setActionPlanCategory(esgActionPlanCategory.get(size - 1));
        }
      });
    }
  }
}
