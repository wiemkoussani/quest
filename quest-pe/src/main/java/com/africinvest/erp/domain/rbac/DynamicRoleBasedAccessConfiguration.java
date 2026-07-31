package com.africinvest.erp.domain.rbac;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.Role;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DynamicRoleBasedAccessConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToMany(targetEntity = Role.class)
  @JoinTable(name = "DYNAMIC_ACCESS_CONFIGURATION_ROLES", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ROLE_ID", referencedColumnName = "id"))
  private List<Role> roles;

  @OneToMany(mappedBy = "relatedConfiguration")
  private List<RoleBasedAccessConfiguration> roleBasedAccessConfiguration;

  @OneToOne
  private Deal relatedDeal;

  @OneToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity relatedTo;

  @OneToOne
  private Role generatedRole;

  public DynamicRoleBasedAccessConfiguration() {
    this.roles = new ArrayList<Role>();
    this.roleBasedAccessConfiguration = new ArrayList<RoleBasedAccessConfiguration>();
  }
}
