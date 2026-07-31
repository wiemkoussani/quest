package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.enumerations.MetricSectionTypeEnum;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricSection {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column
  private Date creationDate;

  @OneToMany(mappedBy = "subSection")
  private Set<Metric> metrics;

  @Column
  private String name;

  @ManyToOne
  @JoinColumn(name = "parentSection_id")
  private MetricSection parentSection;

  @OneToMany(mappedBy = "parentSection")
  private Set<MetricSection> subSections;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MetricSectionTypeEnum type;

  @OneToOne(fetch = FetchType.LAZY)
  private SpecificMetricMeta specificMetricMeta;

  public MetricSection() {
    metrics = new HashSet<Metric>();
    subSections = new HashSet<MetricSection>();
  }
}
