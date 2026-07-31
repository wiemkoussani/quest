package com.africinvest.migration.partitions.bloc8;

import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_84_0__setOtherParameterToAllActionPlanResponsibles extends BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  private final ESGActionPlanRepository actionPlanRepository = SpringUtility.getBean(
      ESGActionPlanRepository.class);


  @Override

  public void migrate(Context context) throws Exception {
    List<Parameter> otherResponsibleFound = parameterRepository.findByType(
        ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE);
    Parameter otherResponsible = new Parameter();

    if (otherResponsibleFound.size() == 0) {
      otherResponsible.setType(ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE);
      otherResponsible.setActive(true);
      otherResponsible.setValue("Other");
      otherResponsible.setSortRank(0);
      otherResponsible = parameterRepository.save(otherResponsible);
    } else {
      otherResponsible = otherResponsibleFound.get(0);
    }

    List<ESGActionPlan> allActionPlans = (List<ESGActionPlan>) actionPlanRepository.findAll();
    for (ESGActionPlan plan : allActionPlans) {
      if (plan.getOtherResponsible() != null && !plan.getOtherResponsible().equals("")) {
        plan.setResponsibles(new ArrayList<>(List.of(otherResponsible)));
      }
    }
  }
}
