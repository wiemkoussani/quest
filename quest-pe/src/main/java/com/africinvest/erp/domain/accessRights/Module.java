package com.africinvest.erp.domain.accessRights;

import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class Module {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(unique = true)
  private AccessRightsModuleEnum name;

  @OneToOne
  private Privilege ownerPrivilege;

  @OneToOne
  private Privilege fundTeamPrivilege;

  @OneToOne
  private Privilege dealTeamPrivilege;

  @OneToOne
  private Privilege publicPrivilege;

  @OneToMany(mappedBy = "module")
  private Set<SharingRule> sharingRuleSet;

  @Column
  private Boolean auditField = false;
}
