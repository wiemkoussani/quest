package com.africinvest.erp.domain.financial;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FinancialComparisonParameters {

  @ManyToOne
  private FinancialComparisonBloc firstBloc;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String operation;

  @ManyToOne
  private FinancialComparisonBloc secondBloc;
}
