package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.workflow.Status;
import jakarta.persistence.Column;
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
public class OverviewFieldsStatusConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private boolean mandatory;

  @Column
  private boolean displayed = true;

  @ManyToOne(fetch = FetchType.LAZY)
  private Status status;

  @ManyToOne
  private OverviewFields associatedField;

  public OverviewFieldsStatusConfiguration(Status status, OverviewFields associatedField) {
    this.status = status;
    this.associatedField = associatedField;
  }

  public OverviewFieldsStatusConfiguration() {
  }
}
