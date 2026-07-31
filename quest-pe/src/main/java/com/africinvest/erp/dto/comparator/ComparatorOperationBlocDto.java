package com.africinvest.erp.dto.comparator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComparatorOperationBlocDto {

  private Long id;

  private String operation;

  private ComparatorIndicatorBlocDto firstBloc;

  private ComparatorIndicatorBlocDto secondBloc;

  public ComparatorOperationBlocDto() {
    this.firstBloc = new ComparatorIndicatorBlocDto();
    this.secondBloc = new ComparatorIndicatorBlocDto();
  }
}
