package com.africinvest.migration.partitions.bloc10_3;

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

public class V1_115_0__setResponsibleCategoryToOtherWhenOtherResponsibleIsNotNull extends
    BaseJavaMigration {

  private final ESGActionPlanRepository actionPlanRepository =
      SpringUtility.getBean(ESGActionPlanRepository.class);
  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<ESGActionPlan> all = (List<ESGActionPlan>) actionPlanRepository.findAll();
    List<Parameter> otherResponsibleFound = parameterRepository
        .findByValueLikeAndTypeInAndActiveTrue(
            "Other",
            new ArrayList<>(List.of(ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE))
        );

    all.forEach(actionPlan -> {
      if (actionPlan.getOtherResponsible() != null &&
          !actionPlan.getOtherResponsible().equals("")) {
        actionPlan.setResponsibleCategory(otherResponsibleFound.get(0));
      }
    });
  }

}
