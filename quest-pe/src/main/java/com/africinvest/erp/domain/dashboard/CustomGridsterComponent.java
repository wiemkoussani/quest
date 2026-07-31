package com.africinvest.erp.domain.dashboard;

import java.io.Serializable;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomGridsterComponent extends CustomGridsterItem implements Serializable {

  @Column(name = "component_key")
  private String key;

  @OneToMany
  private List<FinancialChartsDefinition> chartsDefinition;
}
