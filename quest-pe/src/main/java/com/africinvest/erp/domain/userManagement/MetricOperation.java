package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.parameter.Parameter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricOperation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private boolean active = true;

  @Column
  private String label;

  private String operation;

  @OneToOne
  private Parameter metricCategory;

  public MetricOperation(String label, String operation, Parameter metricCategory) {
    this.label = label;
    this.operation = operation;
    this.metricCategory = metricCategory;
  }

}
