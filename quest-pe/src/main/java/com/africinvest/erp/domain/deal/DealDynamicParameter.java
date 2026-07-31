package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
public class DealDynamicParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private double value;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  private DealOpportunity dealOpportunity;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter parameter;

}
