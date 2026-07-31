package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyMetricsDto {

  private CompanyNameDto company;
  private List<MetricTemplateInstanceDto> metricTemplateInstanceList;

  public CompanyMetricsDto() {
  }

  public CompanyMetricsDto(CompanyNameDto company,
      List<MetricTemplateInstanceDto> metricTemplateInstanceList) {
    this.company = company;
    this.metricTemplateInstanceList = metricTemplateInstanceList;
  }
}
