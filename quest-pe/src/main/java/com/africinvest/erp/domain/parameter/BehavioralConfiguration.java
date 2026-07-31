package com.africinvest.erp.domain.parameter;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Deprecated
public class BehavioralConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "boolean default false")
  private boolean enableTwoFA;

  public BehavioralConfiguration() {
  }
}
