package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class SpecificMetricMeta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  private MetricSection metricSection;

  @OneToOne(fetch = FetchType.LAZY)
  private Template specificTemplate;

  @ManyToOne(targetEntity = Parameter.class) //TODO Omar
  private Parameter categoryParam;

  public SpecificMetricMeta() {
  }
}
