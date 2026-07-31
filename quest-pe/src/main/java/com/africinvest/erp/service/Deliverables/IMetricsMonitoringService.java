package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.MetricAggregationRequest;
import com.africinvest.erp.dto.MetricsAggregationDto;

import java.util.List;

public interface IMetricsMonitoringService {

  List<MetricsAggregationDto> getAggregationTable(MetricAggregationRequest request);
}
