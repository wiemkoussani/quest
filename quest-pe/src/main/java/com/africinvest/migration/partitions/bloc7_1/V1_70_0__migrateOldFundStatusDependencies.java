package com.africinvest.migration.partitions.bloc7_1;

import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.FundStatusParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_70_0__migrateOldFundStatusDependencies extends BaseJavaMigration {

  private final FundRepository fundRepository = SpringUtility.getBean(
      FundRepository.class);
  private final FundStatusParameterRepository fundStatusParameterRepository = SpringUtility.getBean(
      FundStatusParameterRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.FUND_STATUS).stream()
        .forEach(status -> {
          FundStatusParameter statusParam = fundStatusParameterRepository.findByValue(
              status.getValue());
          fundRepository.migrateFundStatusParameter(status, statusParam);
        });
  }

}
