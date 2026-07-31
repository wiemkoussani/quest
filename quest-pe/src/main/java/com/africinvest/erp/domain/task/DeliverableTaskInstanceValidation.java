package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DeliverableTaskInstanceValidation extends Task implements ArchivableByUsers {


  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "DeliverableTaskInstanceValidation_ArchivedByUsers", joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> archivedByUsers;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser concernedUser;


  @ManyToOne(fetch = FetchType.LAZY)
  private DeliverableTaskInstance deliverableTaskInstance;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "DeliverableTaskInstanceValidation_CategoriesToValidate",
      joinColumns = @JoinColumn(name = "TASK_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "CATEGORY_ID", referencedColumnName = "id")
  )
  private List<Parameter> categoriesToValidate;

  @Column(columnDefinition = "boolean default false")
  private Boolean isIncludedUsersAfterSending;

  public DeliverableTaskInstanceValidation() {
    this.archivedByUsers = new ArrayList<>();
    this.categoriesToValidate = new ArrayList<>();
  }

  public DeliverableTaskInstanceValidation(AIUser concernedUser, DeliverableTaskInstance deliverableTaskInstance,
      List<Parameter> categoriesToValidate, Boolean isIncludedUsersAfterSending) {
    this.concernedUser = concernedUser;
    this.deliverableTaskInstance = deliverableTaskInstance;
    this.categoriesToValidate = categoriesToValidate;
    this.isIncludedUsersAfterSending = isIncludedUsersAfterSending;
    this.archivedByUsers = new ArrayList<>();
    this.setCreationDate(new Date());
  }
}
