package com.africinvest.erp.domain.parameter;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class GlobalParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToMany
  private List<OrderedParameter> scenario;

  @Column(columnDefinition = "boolean default false")
  private boolean isWithoutScenarioIncluded;

  @Column
  private Long templateRuleStrategyRefCompanyId; // Last Company ID at the moment when user switched to new companies only strategy

  public GlobalParameter() {
    this.scenario = new ArrayList<>();
  }
}
