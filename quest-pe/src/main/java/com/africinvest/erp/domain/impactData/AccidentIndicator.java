package com.africinvest.erp.domain.impactData;

import jakarta.persistence.Column;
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
public class AccidentIndicator {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;

  @Column(columnDefinition = "TEXT")
  private String accidentType;

  @Column
  private Boolean defaultType;

  @Column
  private Integer sortRank;
}
