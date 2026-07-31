package com.africinvest.erp.dto.comparator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricComparatorBlocDto {

  private Long id;

  private ComparatorIndicatorBlocDto indicatorBloc;

  private ComparatorOperationBlocDto operationBloc;

  public MetricComparatorBlocDto() {
    this.indicatorBloc = new ComparatorIndicatorBlocDto();
    this.operationBloc = new ComparatorOperationBlocDto();
  }
}
