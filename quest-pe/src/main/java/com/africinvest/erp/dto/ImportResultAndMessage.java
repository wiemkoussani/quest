package com.africinvest.erp.dto;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportResultAndMessage {

  private List<MetricTemplateInstance> metricTemplateInstanceList;
  private String notificationMessage;
}
