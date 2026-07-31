package com.africinvest.erp.domain.workflow;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class ChecklistInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "definition", columnDefinition = "LONGTEXT")
  private String definition;

  @Column
  private Date creationTime;

  @ManyToOne
  @Deprecated(since = "23 oct 2023, use checklistMetaData instead")
  private CustomChecklist customChecklist;

  @OneToMany(targetEntity = ChecklistData.class, mappedBy = "checklistInstance")
  private List<ChecklistData> checklistData;

  @OneToOne
  private ProcessChecklistDefinition processChecklistDefinition;

  @OneToOne
  private CustomChecklist checklistMetaData;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ChecklistInstance that = (ChecklistInstance) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
