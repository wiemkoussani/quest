package com.africinvest.erp.domain.workflow;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CustomChecklist {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column(columnDefinition = "tinyint(1) default 1")
  private boolean active;

  @Column
  private String name;

  @Column
  private String description;

  @Deprecated(since = "23 oct 2023, use checklistInstance instead")
  @OneToMany(targetEntity = ChecklistInstance.class, mappedBy = "customChecklist")
  private List<ChecklistInstance> checklistInstances;

  @OneToOne(mappedBy = "checklistMetaData")
  private ChecklistInstance checklistInstance;

  public CustomChecklist() {
    this.checklistInstances = new ArrayList<ChecklistInstance>();
  }
}
