package com.africinvest.erp.domain.dashboard;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialDashboardMetric {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String MetricKey;

  @ManyToOne
  private Company company;

  @ManyToOne
  private TemplateInstance templateInstance;

  public FinancialDashboardMetric() {
  }
}
