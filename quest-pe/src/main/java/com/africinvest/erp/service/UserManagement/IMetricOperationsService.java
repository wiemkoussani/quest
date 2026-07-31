package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.dto.userManagement.MetricOperationDto;

import java.util.Map;

public interface IMetricOperationsService {
  Map<String, MetricOperationDto> getMetricOperationsMap();

  void updateMetricOperations();
}
