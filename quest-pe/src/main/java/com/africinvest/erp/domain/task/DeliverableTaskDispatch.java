package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.DeliverableTemplateSelectionStrategyEnum;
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
public class DeliverableTaskDispatch extends Task implements ArchivableByUsers {

  @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  private DeliverableTaskRequest deliverableTaskRequest;

  @ManyToMany
  @JoinTable(name = "TaskDispatch_taskOwners", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> taskOwners;

  @ManyToMany
  @JoinTable(name = "TaskDispatch_UsersValidators", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> usersValidators;

  @ManyToMany
  @JoinTable(name = "TaskDispatch_CompaniesValidators", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"))
  private List<Company> companiesValidators;

  @OneToMany(mappedBy = "taskDispatch", orphanRemoval = true)
  private List<DeliverableTaskInstance> taskInstanceList;

  @ManyToMany(targetEntity = Template.class)
  @JoinTable(name = "DeliverableTaskDispatch_Template", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_Profile_Id", referencedColumnName = "id"))
  private List<Template> templateList;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskDispatch_DeliverablePeriodIdentifier", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "identifier_Id", referencedColumnName = "id"))
  private List<DeliverablePeriodIdentifier> periodList;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private DeliverableTemplateSelectionStrategyEnum templateSelectionStrategy;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskDispatch_Parameter", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "category_Id", referencedColumnName = "id"))
  private List<Parameter> categoryList;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "DeliverableTaskDispatch_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  public DeliverableTaskDispatch() {
    this.taskOwners = new ArrayList<>();
    this.usersValidators = new ArrayList<>();
    this.companiesValidators = new ArrayList<>();
    this.taskInstanceList = new ArrayList<>();
    this.templateList = new ArrayList<>();
    this.periodList = new ArrayList<>();
    this.categoryList = new ArrayList<>();
  }
}
