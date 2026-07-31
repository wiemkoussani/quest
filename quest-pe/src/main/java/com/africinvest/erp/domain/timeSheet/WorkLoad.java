package com.africinvest.erp.domain.timeSheet;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class WorkLoad {

  @ManyToOne
  WorkCategory category;

  double volume;

  public WorkLoad() {
  }
}
