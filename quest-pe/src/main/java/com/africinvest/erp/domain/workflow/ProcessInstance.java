package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.ProcessInstanceStateEnum;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ProcessInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne
  private ProcessDefinition processDefinition;

  @ManyToOne
  private Deal deal;

  @OneToMany(mappedBy = "processInstance")
  private List<ProcessInstanceReachedStep> processInstanceReachedSteps;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ProcessInstanceStateEnum state;

  @ManyToOne(fetch = FetchType.LAZY)
  private DynamicStatusModificationRequest dynamicStatusModificationRequest;

  @ManyToMany(fetch = FetchType.LAZY)
  private List<Deal> coInvDeals = new ArrayList<>();

  public ProcessInstance() {
  }

  public ProcessInstance(Deal deal, ProcessDefinition processDefinition) {
    this.deal = deal;
    this.processDefinition = processDefinition;
    this.processInstanceReachedSteps = new ArrayList<>();
  }


  public void addProcessInstanceReachedStep(ProcessInstanceReachedStep processInstanceReachedStep) {
    this.processInstanceReachedSteps.add(processInstanceReachedStep);
  }

  public ProcessInstanceReachedStep getLastReachedStep() {
    int maxRank = -1;
    ProcessInstanceReachedStep last = null;
    for (ProcessInstanceReachedStep aReachedStep : this.processInstanceReachedSteps) {
      if (aReachedStep.getProcessStepDefinition().getRank() > maxRank) {
        last = aReachedStep;
        maxRank = last.getProcessStepDefinition().getRank();
      }
    }
    return last;
  }
}
