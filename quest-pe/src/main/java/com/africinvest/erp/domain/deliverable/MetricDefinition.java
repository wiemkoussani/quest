package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.enumerations.Language;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

//@Embeddable
@Audited
@Getter
@Setter
@Entity
public class MetricDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private Language language;

  @Column(columnDefinition = "TEXT")
  private String definition;

  public MetricDefinition() {
  }

  public MetricDefinition(Language language, String definition) {
    this.language = language;
    this.definition = definition;
  }

}
