package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricConfigurationVerbose {

  private MetricConfiguration metricConfiguration;
  private Set<Long> templateIds;
}
