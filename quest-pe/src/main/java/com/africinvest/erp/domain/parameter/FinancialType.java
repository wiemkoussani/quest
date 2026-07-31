package com.africinvest.erp.domain.parameter;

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
public class FinancialType {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String value;

  @Column(name = "reduced", columnDefinition = "boolean default false")
  private boolean reduced;

  @Column
  private Integer sortRank;
}
