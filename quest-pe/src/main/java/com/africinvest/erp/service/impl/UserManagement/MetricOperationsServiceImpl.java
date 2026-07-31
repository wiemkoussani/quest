package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.converters.mappers.MetricOperationMapper;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.MetricOperation;
import com.africinvest.erp.dto.userManagement.MetricOperationDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.MetricOperationRepository;
import com.africinvest.erp.service.UserManagement.IMetricOperationsService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.CaseUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetricOperationsServiceImpl implements IMetricOperationsService {

  private final MetricOperationMapper metricOperationMapper;

  private final MetricOperationRepository metricOperationRepository;

  private final ParameterRepository parameterRepository;

  @Override
  public Map<String, MetricOperationDto> getMetricOperationsMap() {
    return new HashMap<>(metricOperationRepository.findAllByActiveTrue().stream().collect(
        Collectors.toMap(MetricOperation::getOperation,
            metricOperationMapper::metricOperationToMetricOperationDto)));
  }

  @Override
  @Transactional
  public void updateMetricOperations() {
    List<Parameter> parameters = parameterRepository.findAllByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);

    Map<Parameter, MetricOperation> savedMetricOperations = metricOperationRepository.findAllByActiveTrue()
        .stream()
        .collect(Collectors.toMap(MetricOperation::getMetricCategory, mo -> mo));

    List<MetricOperation> metricOperationsToSave = new ArrayList<>();

    for (Parameter parameter : parameters) {
      MetricOperation metricOperation = savedMetricOperations.get(parameter);

      if (metricOperation == null) {
        metricOperationsToSave.add(new MetricOperation(
            parameter.getValue(),
            "EnableDisable" + CaseUtils.toCamelCase(parameter.getValue(), true, ' '),
            parameter
        ));
      } else {
        metricOperation.setLabel(parameter.getValue());
        metricOperation.setOperation("EnableDisable" + CaseUtils.toCamelCase(parameter.getValue(), true, ' '));
        metricOperationsToSave.add(metricOperation);
      }
    }

    if (!metricOperationsToSave.isEmpty()) {
      metricOperationRepository.saveAll(metricOperationsToSave);
    }
    metricOperationRepository.updateActiveByMetricCategory(parameters);
  }

}
