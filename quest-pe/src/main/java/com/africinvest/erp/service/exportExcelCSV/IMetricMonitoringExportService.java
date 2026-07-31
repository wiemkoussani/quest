package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.MetricAggregationRequest;
import com.africinvest.erp.dto.document.DocumentDto;

public interface IMetricMonitoringExportService {

  public DocumentDto exportMetricMonitoring(MetricAggregationRequest request);
}
