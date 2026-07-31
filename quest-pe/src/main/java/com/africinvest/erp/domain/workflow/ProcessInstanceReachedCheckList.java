package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.ProcessInstanceChecklistStateEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;


@Entity
@Audited
@Getter
@Setter
public class ProcessInstanceReachedCheckList {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private ProcessChecklistDefinition processChecklistDefinition;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ProcessInstanceChecklistStateEnum state;

  @OneToOne
  private ProcessInstanceReachedStep processInstanceReachedStep;

  @OneToMany(mappedBy = "processInstanceReachedCheckList")
  private List<ChecklistTask> checklistTasks;

  public ProcessInstanceReachedCheckList() {
    this.state = ProcessInstanceChecklistStateEnum.PENDING;
    this.checklistTasks = new ArrayList<>();
  }

  public void addAllChecklistTasks(List<ChecklistTask> checklistTasks) {
    checklistTasks.addAll(checklistTasks);
  }
}
