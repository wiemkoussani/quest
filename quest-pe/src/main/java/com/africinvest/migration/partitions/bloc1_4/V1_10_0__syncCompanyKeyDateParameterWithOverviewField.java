package com.africinvest.migration.partitions.bloc1_4;

import static java.util.stream.Collectors.toSet;

import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_10_0__syncCompanyKeyDateParameterWithOverviewField extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);
  private final IParameterService parameterService = SpringUtility.getBean(IParameterService.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<CompanyKeyDateParameter> inactiveParameters = companyKeyDateParameterRepository.findByActiveFalse();
    List<OverviewFields> overviewFieldsToBeDeleted = overviewFieldsRepository.findOverviewFieldsByValues(
        inactiveParameters.stream().map(CompanyKeyDateParameter::getValue).collect(toSet()));
    parameterService.deleteOverviewField(overviewFieldsToBeDeleted);
  }
}
