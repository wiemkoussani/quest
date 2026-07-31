package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricData {

  private MetricReportingFormatEnum format;

  private String label;

  private String value;

  private String group;

  private String periodIdentifier;

  private String template;

  private String key;

  private Long metricTemplateInstanceId;

  public MetricData(MetricReportingFormatEnum format, String label, String value, String group,
      String periodIdentifier, String template, String key) {
    this.format = format;
    this.label = label;
    this.value = value;
    this.group = group;
    this.periodIdentifier = periodIdentifier;
    this.template = template;
    this.key = key;
  }
}
