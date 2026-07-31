package com.africinvest.erp.domain.deliverable;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricComparatorChartConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String xTitle;

  @Column
  private String yTitle;

  @OneToMany(targetEntity = ComparatorChartPoint.class)
  private List<ComparatorChartPoint> chartPoints;

  public MetricComparatorChartConfiguration() {
    this.chartPoints = new ArrayList<ComparatorChartPoint>();
  }
}
