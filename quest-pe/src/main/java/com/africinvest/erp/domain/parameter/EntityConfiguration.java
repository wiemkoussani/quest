package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Audited
@Getter
@Setter
public class EntityConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ENTITY_CONFIGURATION_DELETION_REFERRED_USERS", joinColumns = @JoinColumn(name = "DELETION_CONFIGURATION_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "REFERRED_USER_ID", referencedColumnName = "id"))
  private List<AIUser> deletionReferredUsers;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ENTITY_CONFIGURATION_TOP_MANAGEMENT_USERS", joinColumns = @JoinColumn(name = "CONFIGURATION_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "TOP_MANAGEMENT_USER_ID", referencedColumnName = "id"))
  private List<AIUser> topManagementUsers;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ENTITY_CONFIGURATION_PRIMAREY_ASSESSEMENT_USERS", joinColumns = @JoinColumn(name = "CONFIGURATION_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PRIMAREY_ASSESSEMENT_USER_ID", referencedColumnName = "id"))
  private List<AIUser> primaryAssessmentUsers;

  @Column
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityEnumType relatedEntityType;

  @Column(columnDefinition = "boolean default false")
  private Boolean deleteValidationRequired;

  @Column(columnDefinition = "boolean default false")
  private Boolean taskOpportunityValidationRequired;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "ACCESS_RIGHT_REFERRED_USERS", joinColumns = @JoinColumn(name = "ACCESS_RIGHT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "REFERRED_USER_ID", referencedColumnName = "id"))
  private List<AIUser> accessRightReferredUsers;

  @Column(columnDefinition = "boolean default false")
  private Boolean accessRightValidationRequired;

  @Column(columnDefinition = "boolean default false")
  private Boolean includeSuperAdminForDeleteValidation;

  @Column(columnDefinition = "boolean default false")
  private Boolean includeSuperAdminForRbacValidation;

  public EntityConfiguration() {
    this.topManagementUsers = new ArrayList<>();
    this.primaryAssessmentUsers = new ArrayList<>();
  }
}
