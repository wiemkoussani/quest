package com.africinvest.migration.partitions.bloc118;

import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public class V1_535_0__addInvestmentRateParameter extends BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
          ParameterRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    List<Parameter> invRateParams=parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.INVESTMENT_RATE);
    if(invRateParams.isEmpty())
    {
      Parameter newInvRateParam = new Parameter();
      newInvRateParam.setActive(true);
      newInvRateParam.setType(ParameterTypeEnum.INVESTMENT_RATE);
      newInvRateParam.setValue("15%");
      newInvRateParam.setSortRank(1);
      parameterRepository.save(newInvRateParam);

    }




  }


}
