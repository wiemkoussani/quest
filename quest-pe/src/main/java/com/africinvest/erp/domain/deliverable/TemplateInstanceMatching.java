package com.africinvest.erp.domain.deliverable;

import java.util.List;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TemplateInstanceMatching {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(targetEntity = TemplateInstance.class)
  private TemplateInstance firstTemplate;

  @ManyToOne(targetEntity = TemplateInstance.class)
  private TemplateInstance secondTemplate;

  @ElementCollection
  @CollectionTable(name = "Metrics_Matching", joinColumns = @JoinColumn(name = "template_matching_id", referencedColumnName = "id"))
  private List<MetricMatching> metricMatchList;

  public TemplateInstanceMatching() {
  }
}
