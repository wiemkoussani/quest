package com.africinvest.erp.domain.workflow;

import java.util.List;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessArtifactDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private String label;

  @Column
  private String description;

  @Column
  private boolean isRequired;

  @Column
  private int requiredValidations;

  @Column
  private boolean isSuperAdminsIncludedAsValidators;

  @ManyToOne(fetch = FetchType.LAZY)
  private ProcessStepDefinition processStepDefinition;

  @ManyToMany
  @JoinTable(name = "processArtifact_uploaders", joinColumns = @JoinColumn(name = "processArtifact_id"), inverseJoinColumns = @JoinColumn(name = "UPLOADER_ID"))
  private List<TeamMember> uploaders;

  @ManyToMany
  @JoinTable(name = "processArtifact_validators", joinColumns = @JoinColumn(name = "processArtifact_id"), inverseJoinColumns = @JoinColumn(name = "VALIDATOR_ID"))
  private List<TeamMember> validators;

  public ProcessArtifactDefinition() {
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ProcessArtifactDefinition that = (ProcessArtifactDefinition) o;
    return id.equals(that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
