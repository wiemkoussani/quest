package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.MetricMatching;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateMatchingDto {

  private TemplateInstanceDto firstTemplate;

  private TemplateInstanceDto secondTemplate;

  private List<MetricMatching> metricMatchingList;

  public TemplateMatchingDto() {
  }

  public TemplateMatchingDto(TemplateInstanceDto firstTemplate, TemplateInstanceDto secondTemplate,
      List<MetricMatching> metricMatchingList) {
    this.firstTemplate = firstTemplate;
    this.secondTemplate = secondTemplate;
    this.metricMatchingList = metricMatchingList;
  }
}
