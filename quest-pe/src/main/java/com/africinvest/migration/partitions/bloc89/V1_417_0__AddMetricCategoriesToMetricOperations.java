package com.africinvest.migration.partitions.bloc89;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.MetricOperation;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.MetricOperationRepository;
import com.africinvest.migration.SpringUtility;
import org.apache.commons.text.CaseUtils;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class V1_417_0__AddMetricCategoriesToMetricOperations extends BaseJavaMigration {

  private final MetricOperationRepository metricOperationRepository = SpringUtility.getBean(MetricOperationRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(ParameterRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Parameter> parameters = parameterRepository.findAllByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);
    Set<Parameter> savedParameters = metricOperationRepository.findAllByActiveTrue()
        .stream()
        .map(MetricOperation::getMetricCategory)
        .collect(Collectors.toSet());

    List<MetricOperation> metricOperations = parameters.stream()
        .filter(parameter -> !savedParameters.contains(parameter))
        .map(parameter -> new MetricOperation(
            parameter.getValue(),
            "EnableDisable" + CaseUtils.toCamelCase(parameter.getValue(), true, ' '),
            parameter
        ))
        .toList();

    if (!metricOperations.isEmpty()) {
      metricOperationRepository.saveAll(metricOperations);
    }

  }
}
