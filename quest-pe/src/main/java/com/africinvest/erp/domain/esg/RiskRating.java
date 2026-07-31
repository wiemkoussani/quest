package com.africinvest.erp.domain.esg;

import com.africinvest.erp.domain.parameter.Parameter;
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
public class RiskRating {

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter currExitLevel;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter entryLevel;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter riskType;
}
