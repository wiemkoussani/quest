package com.africinvest.erp.domain.rbac;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.enumerations.OperationTypeEnum;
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
public class RoleBasedAccessConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToMany(targetEntity = Role.class)
  @JoinTable(name = "ACCESS_CONFIGURATION_ROLES", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"))
  private List<Role> roles;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ACCESS_CONFIGURATION_WHITE_LIST_USERS", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> whiteListUsers;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ACCESS_CONFIGURATION_BLACK_LIST_USERS", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> blackListUsers;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private OperationTypeEnum operation;

  @ManyToOne
  private DynamicRoleBasedAccessConfiguration relatedConfiguration;

  public RoleBasedAccessConfiguration() {
    this.roles = new ArrayList<Role>();
    this.whiteListUsers = new ArrayList<AIUser>();
    this.blackListUsers = new ArrayList<AIUser>();
  }
}
