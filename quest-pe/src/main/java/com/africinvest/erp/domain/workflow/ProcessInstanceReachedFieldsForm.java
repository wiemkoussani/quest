package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum;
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
public class ProcessInstanceReachedFieldsForm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition;

  @OneToOne
  private ProcessInstanceReachedStep processInstanceReachedStep;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ProcessInstanceFieldsFormStateEnum state;
  @OneToMany(mappedBy = "processInstanceFieldsForm")
  private List<FillFieldsFormTask> fieldsFormTasks;

  public ProcessInstanceReachedFieldsForm() {
    this.state = ProcessInstanceFieldsFormStateEnum.PENDING;
    this.fieldsFormTasks = new ArrayList<>();
  }

  public void addAllFieldsFormTasks(List<FillFieldsFormTask> fieldsFormTasks) {
    this.fieldsFormTasks.addAll(fieldsFormTasks);
  }

}
