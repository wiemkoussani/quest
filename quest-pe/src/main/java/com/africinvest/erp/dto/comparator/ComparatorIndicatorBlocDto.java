package com.africinvest.erp.dto.comparator;

import com.africinvest.erp.dto.deliverables.MetricDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComparatorIndicatorBlocDto {

  private Long id;

  private TemplateDto template;

  private MetricDto metric;

  private String identifier;

  public ComparatorIndicatorBlocDto() {

  }
}
