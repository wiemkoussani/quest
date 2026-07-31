package com.africinvest.migration.partitions.bloc39;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_226_0__addOtherParameterForOtherCompanyType extends
    BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Parameter> otherParameters = parameterRepository.findParameterByValueAndType("Other", ParameterTypeEnum.OTHER_COMPANY_TYPE);
    if (otherParameters.isEmpty()) {
      Parameter otherParameter = new Parameter();
      otherParameter.setValue("Other");
      otherParameter.setActive(true);
      otherParameter.setSortRank(26);
      otherParameter.setType(ParameterTypeEnum.OTHER_COMPANY_TYPE);
      parameterRepository.save(otherParameter);
    }
  }
}
