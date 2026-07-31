package com.africinvest.erp.dto.deliverables;

import java.util.Set;
import java.util.TreeSet;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricSectionDto implements Comparable<MetricSectionDto> {

  private boolean active;

  private Long id;

  private Set<MetricDto> metrics;

  private String name;

  private MetricSectionNameDto parentSection;

  private Set<MetricSectionDto> subSections;

  public MetricSectionDto() {
    metrics = new TreeSet<>();
    subSections = new TreeSet<>();
  }

  @Override
  public int compareTo(MetricSectionDto other) {
    return getName().compareTo(other.getName());
  }
}
