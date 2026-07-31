package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;

public interface ICompanyMetricTemplateInstanceService {
  MetricTemplateInstanceDto createMetricTemplateInstanceForFirstSubmission(
      MetricValueDto metricDto, Period period);
}
