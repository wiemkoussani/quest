package com.africinvest.erp.domain.financial;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PortalComparatorBloc {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(targetEntity = FinancialComparisonBloc.class)
  private FinancialComparisonBloc indicatorBloc;

  @OneToOne(targetEntity = FinancialComparisonParameters.class)
  private FinancialComparisonParameters operationBloc;

  public PortalComparatorBloc() {
  }
}
