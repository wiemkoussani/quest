package com.africinvest.migration.partitions.bloc39;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_227_0__addSicarParameter extends
    BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Parameter> sicarParameters = parameterRepository.findParameterByValueAndType("SICAR", ParameterTypeEnum.OTHER_COMPANY_TYPE);
    if (sicarParameters.isEmpty()) {
      Parameter sicarParameter = new Parameter();
      sicarParameter.setValue("SICAR");
      sicarParameter.setActive(true);
      sicarParameter.setSortRank(25);
      sicarParameter.setType(ParameterTypeEnum.OTHER_COMPANY_TYPE);
      parameterRepository.save(sicarParameter);
    }
  }
}
