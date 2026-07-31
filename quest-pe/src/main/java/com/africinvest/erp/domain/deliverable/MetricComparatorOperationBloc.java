package com.africinvest.erp.domain.deliverable;

import jakarta.persistence.Column;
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
public class MetricComparatorOperationBloc {

  @ManyToOne
  private MetricComparatorIndicatorBloc firstBloc;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String operation;

  @ManyToOne
  private MetricComparatorIndicatorBloc secondBloc;

  public MetricComparatorOperationBloc() {
  }
}
