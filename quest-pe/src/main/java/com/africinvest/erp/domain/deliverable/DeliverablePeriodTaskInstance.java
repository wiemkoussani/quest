package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DeliverablePeriodTaskInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private DeliverablePeriodIdentifier periodIdentifier;

  @ManyToOne(fetch = FetchType.LAZY)
  private TemplateData templateData;

  @ManyToOne(fetch = FetchType.LAZY)
  private DeliverableTaskInstance taskInstance;
}
