package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodTaskInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
public class DeliverableTaskInstance extends Task implements ArchivableByUsers {

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private DeliverableTaskValidationTypeEnum validationType;

  @ManyToOne(fetch = FetchType.LAZY)
  private DeliverableTaskDispatch taskDispatch;

  @OneToMany(mappedBy = "taskInstance", cascade = CascadeType.REMOVE)
  private List<DeliverablePeriodTaskInstance> periodTaskInstanceList;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company companyValidator;


  @ManyToOne(fetch = FetchType.LAZY)
  private Company sicarCompany;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(
      name = "DeliverableTaskInstance_UserValidators",
      joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> userValidators;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(
      name = "DeliverableTaskInstance_ArchivedByUsers",
      joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  @Column
  private boolean archivedTaskForCompany;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @OneToMany(mappedBy = "deliverableTaskInstance", cascade = CascadeType.REMOVE)
  private List<DeliverableTaskInstanceValidation> taskInstanceValidations;

  @NotAudited
  @OneToMany(mappedBy = "deliverableTaskInstance", cascade = CascadeType.REMOVE)
  private List<DeliverableTaskInstanceValidationStatusHistory>
      taskInstanceValidationStatusHistories;

  public DeliverableTaskInstance() {
    this.userValidators = new ArrayList<>();
    this.archivedByUsers = new ArrayList<>();
    this.periodTaskInstanceList = new ArrayList<>();
    this.taskInstanceValidations = new ArrayList<>();
    this.taskInstanceValidationStatusHistories = new ArrayList<>();
  }
}
