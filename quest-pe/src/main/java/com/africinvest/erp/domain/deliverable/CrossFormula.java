package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.CrossFormulaOperationEnum;
import com.africinvest.erp.enumerations.PeriodEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class CrossFormula {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String identifier;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CrossFormulaOperationEnum operation;

  @ManyToOne
  private Template template;

  @Column
  private String metricKey;

  @Column
  private String metricName;

  @ManyToOne
  private OrderedParameter scenario;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private PeriodEnum periodicity;

  @Column
  private Integer yearStart;

  @Column
  private Integer yearEnd;

}
