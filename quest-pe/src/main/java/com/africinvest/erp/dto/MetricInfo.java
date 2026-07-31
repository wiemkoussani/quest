package com.africinvest.erp.dto;

import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricInfo {

  private String template;

  private Long templateInstanceId;

  private String key;

  private String label;

  public MetricInfo() {
  }

  public MetricInfo(String key) {
    this.key = key;
  }

  public MetricInfo(String key, String label) {
    this.key = key;
    this.label = label;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof MetricInfo)) {
      return false;
    }
    MetricInfo that = (MetricInfo) o;
    return Objects.equals(getKey(), that.getKey());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getKey());
  }
}
