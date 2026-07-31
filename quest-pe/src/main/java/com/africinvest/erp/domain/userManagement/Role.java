package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.committee.CommitteeOperation;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.AuditJoinTable;
import org.hibernate.envers.Audited;
import org.springframework.security.core.GrantedAuthority;

@Entity
@Table(name = "roles")
@Audited
@Getter
@Setter
public class Role implements GrantedAuthority {

  /**
   *
   */
  @Column
  private Date creationDate;

  @Column
  private boolean disabled;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToMany(fetch = FetchType.LAZY)
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private Set<Operation> operations;

  @ManyToMany(fetch = FetchType.LAZY)
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private Set<CommitteeOperation> committeeOperations;

  @ManyToMany(fetch = FetchType.LAZY)
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private Set<MetricOperation> metricOperations;

  @Column
  private String role;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ROLE_EMAIL_BLACKLIST", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private List<AIUser> emailBlacklist;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ROLE_PHONE_BLACKLIST", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private List<AIUser> phoneBlacklist;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ROLE_DOCUMENT_BLACKLIST", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  @Fetch(FetchMode.SELECT)
  @AuditJoinTable
  private List<AIUser> documentBlacklist;

  @Enumerated(EnumType.STRING)
  private RoleTypeEnum roleType;

  @ManyToMany(targetEntity = Office.class)
  @JoinTable(name = "ROLE_OFFICES", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OFFICE_ID", referencedColumnName = "id"))
  @AuditJoinTable
  private List<Office> offices;

  @ManyToMany(targetEntity = Role.class)
  @JoinTable(name = "ROLE_STATICROLES", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "STATICROLE_ID", referencedColumnName = "id"))
  @AuditJoinTable
  private List<Role> roles;

  @ManyToMany(targetEntity = Fund.class)
  @JoinTable(name = "ROLE_FUNDS", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"))
  @AuditJoinTable
  private List<Fund> funds;

  @ManyToMany(targetEntity = Deal.class)
  @JoinTable(name = "ROLE_DEALS", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"))
  @AuditJoinTable
  private List<Deal> deals;

  @ManyToMany(targetEntity = Parameter.class)
  @JoinTable(name = "ROLE_POSITIONS", joinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "POSITION_ID", referencedColumnName = "id"))
  @AuditJoinTable
  private List<Parameter> positions;

  public Role() {
    this.operations = new HashSet<Operation>();
    this.emailBlacklist = new ArrayList<AIUser>();
    this.phoneBlacklist = new ArrayList<AIUser>();
    this.documentBlacklist = new ArrayList<AIUser>();
    this.positions = new ArrayList<Parameter>();
    this.committeeOperations = new HashSet<CommitteeOperation>();
    this.metricOperations = new HashSet<>();
  }

  /*
   * (non-Javadoc)
   *
   * @see org.springframework.security.core.GrantedAuthority#getAuthority()
   */
  @Override
  public String getAuthority() {
    return role;
  }

}
