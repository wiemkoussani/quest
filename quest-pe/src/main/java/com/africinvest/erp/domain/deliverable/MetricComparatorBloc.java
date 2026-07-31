package com.africinvest.erp.domain.deliverable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricComparatorBloc {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(targetEntity = MetricComparatorIndicatorBloc.class)
  private MetricComparatorIndicatorBloc indicatorBloc;

  @OneToOne(targetEntity = MetricComparatorOperationBloc.class)
  private MetricComparatorOperationBloc operationBloc;

  public MetricComparatorBloc() {
  }
}
