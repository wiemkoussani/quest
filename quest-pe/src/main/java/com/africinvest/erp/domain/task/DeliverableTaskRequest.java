package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.enumerations.DeliverableTemplateSelectionStrategyEnum;
import com.africinvest.erp.enumerations.PeriodEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DeliverableTaskRequest {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private String name;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private PeriodEnum periodicity;

  @Column(nullable = false)
  private boolean disabled;

  @Column
  private Date lastSendingDate;

  @OneToOne(fetch = FetchType.LAZY, mappedBy = "deliverableTaskRequest")
  private DeliverableTaskDispatch taskDispatch;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private DeliverableTemplateSelectionStrategyEnum templateSelectionStrategy;

  @ManyToMany(targetEntity = Template.class)
  @JoinTable(name = "DeliverableTaskRequest_Template", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_Profile_Id", referencedColumnName = "id"))
  private List<Template> templateList;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskRequest_Parameter", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "category_Id", referencedColumnName = "id"))
  private List<Parameter> categoryList;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskRequest_DeliverablePeriodIdentifier", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "identifier_Id", referencedColumnName = "id"))
  private List<DeliverablePeriodIdentifier> periodList;

  @ManyToMany(targetEntity = UserProfile.class)
  @JoinTable(name = "DeliverableTaskRequest_BeforeValidators", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_Profile_Id", referencedColumnName = "id"))
  private List<UserProfile> beforeValidators;

  @ManyToMany(targetEntity = UserProfile.class)
  @JoinTable(name = "DeliverableTaskRequest_AfterValidators", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_Profile_Id", referencedColumnName = "id"))
  private List<UserProfile> afterValidators;

  @ManyToMany(targetEntity = UserProfile.class)
  @JoinTable(name = "DeliverableTaskRequest_SentToUsers", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_Profile_id", referencedColumnName = "id"))
  private List<UserProfile> sentToUsers;

  @ManyToMany(targetEntity = CompanyProfile.class)
  @JoinTable(name = "DeliverableTaskRequest_SentToCompanies", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "company_Profile_id", referencedColumnName = "id"))
  private List<CompanyProfile> sentToCompanies;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "DeliverableTaskRequest_IncludedUsers", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"))
  private List<AIUser> includedUsers;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "DeliverableTaskRequest_ExcludedUsers", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"))
  private List<AIUser> excludedUsers;

  @ManyToMany(targetEntity = Company.class)
  @JoinTable(name = "DeliverableTaskRequest_IncludedCompanies", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "company_id", referencedColumnName = "id"))
  private List<Company> includedCompanies;

  @ManyToMany(targetEntity = Company.class)
  @JoinTable(name = "DeliverableTaskRequest_ExcludedCompanies", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "company_id", referencedColumnName = "id"))
  private List<Company> excludedCompanies;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskRequest_IncludedUsersAfterSending", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"))
  private Set<AIUser> includedUsersAfterSending;

  @ManyToMany
  @JoinTable(name = "DeliverableTaskRequest_IncludedUsersBeforeSending", joinColumns = @JoinColumn(name = "task_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"))
  private Set<AIUser> includedUsersBeforeSending;

  @Column(columnDefinition = "boolean default false")
  private boolean isPreSendingResponsiblesChecked;

  @Column(columnDefinition = "boolean default false")
  private boolean isValidationResponsiblesChecked;

  public DeliverableTaskRequest() {
    this.includedCompanies = new ArrayList<>();
    this.excludedCompanies = new ArrayList<>();
    this.includedUsers = new ArrayList<>();
    this.excludedUsers = new ArrayList<>();
    this.periodList = new ArrayList<>();
    this.templateList = new ArrayList<>();
    this.categoryList = new ArrayList<>();
    this.includedUsersBeforeSending = new HashSet<>();
    this.includedUsersAfterSending = new HashSet<>();
  }
}
