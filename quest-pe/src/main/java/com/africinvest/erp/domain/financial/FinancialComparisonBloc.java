package com.africinvest.erp.domain.financial;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FinancialComparisonBloc {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String indicator;

  private String quarter;

  private String year;

  public FinancialComparisonBloc() {
    super();
  }

  public FinancialComparisonBloc(String indicator, String quarter, String year) {
    super();
    this.indicator = indicator;
    this.quarter = quarter;
    this.year = year;
  }
}
