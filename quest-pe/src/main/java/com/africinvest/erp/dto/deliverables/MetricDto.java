package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.MetricDefinition;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricDto implements Comparable<MetricDto> {

  private boolean active;

  private Long id;

  private String name;

  private String identifier;

  private MetricReportingFormatEnum reportingFormat;

  private List<MetricDefinition> definitions;

  private ParameterDto quantityType;

  private ParameterDto level;

  private MetricSectionNameDto subSection;

  private String categoryLabel;

  public MetricDto() {
    this.definitions = new ArrayList<MetricDefinition>();
  }

  @Override
  public int compareTo(MetricDto other) {
    return getName().compareTo(other.getName());
  }
}
