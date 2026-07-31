package com.africinvest.erp.dto.deliverables;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsSchemaInjection {

  private TemplateGroupPair templateGroupPair;
  private List<String> metricsSchema;

  public MetricsSchemaInjection() {
  }
}
