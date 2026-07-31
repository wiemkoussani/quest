package com.africinvest.erp.domain.deliverable;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Embeddable
@Audited
@Getter
@Setter
public class MetricMatching {

  private String firstMetricKey;
  private String secondMetricKey;

  public MetricMatching() {
  }
}
