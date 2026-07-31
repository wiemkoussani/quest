package com.africinvest.erp.domain.impactData;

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
public class ImpactAccidents {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;
  @ManyToOne
  private AccidentIndicator indicator;
  @Column(columnDefinition = "TEXT")
  private String comment;
  @Column
  private Long numberOfAccident;
}
