package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.SearchHistory;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.service.chat.IMember;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.erp.service.quartzMail.IMailReceiver;
import com.africinvest.utils.annotations.*;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name = "ai_users")
@Audited
@Getter
@Setter
@AfricinvestEnumValue(AfricinvestEntityEnumType.USER)
@RuleEntity(converter = @EntityConverter(converterClass = AIUserMapper.class, converterFunctionName = "aiUserToAIUserListViewDto"))
public class AIUser extends AfricinvestEntity implements IMailReceiver, UserDetails, Serializable, IMember, MergeMailingTagReplacement,
    LockScreenAware {

  @Column
  private boolean backOffice;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column
  private Date creationDate;

  @Column
  private boolean disabled;

  @Column
  private String email;

  @Column
  private boolean enabled;

  @RuleField
  @Column(name = "firstName")
  private String firstName;

  @OneToOne(fetch = FetchType.LAZY)
  private Document image;

  @ManyToOne(fetch = FetchType.LAZY)
  private Investor investor;

  @RuleField
  @Column(name = "lastName")
  private String lastName;

  @Column
  private String login;

  @Column
  private boolean locked;

  @Column
  private Integer nbFailed = 0;

  @Deprecated
  @Column
  private String password;

  @RuleField(entityName = "role", filter = {@Filter(field = "roleType", values = {"STATIC"}),
      @Filter(field = "disabled", values = {"false"})})
  @ManyToMany(fetch = FetchType.LAZY)
  @Fetch(FetchMode.SELECT)
  private Set<Role> roles;

  @Column
  private Date timeFailed;

  @Column
  private AIUserTypeEnum type;

  @RuleField(parameterTypes = {ParameterTypeEnum.USER_POSITION})
  @OneToOne
  private Parameter position;

  @Deprecated
  @Column
  private boolean mustChangedPassword;

  @Column
  @NotAudited
  private Date lastLoginDate;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(
      name = "USERS_FOLLOWED_CONTACTS",
      joinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"))
  private List<Contact> followedContacts;

  @RuleField(entityName = "officeName")
  @ManyToOne(fetch = FetchType.LAZY)
  private Office office;

  @OneToMany(targetEntity = AIUserLogInfo.class, mappedBy = "loggedUser")
  @NotAudited
  private List<AIUserLogInfo> logInfo;

  @Deprecated
  @Column(columnDefinition = "boolean default false")
  private boolean superAdmin;

  @Column
  private UserAccountStatusEnum accountStatus;

  @Deprecated
  @Column
  private PasswordStatusEnum passwordStatus;

  @Deprecated
  @Column
  private Date lastActivity;

  @Column
  private Date TemporaryAccessStartDate;

  @Column
  private Date TemporaryAccessEndDate;

  @Column(columnDefinition = "boolean default false")
  private boolean TemporaryAccess;

  @RuleField
  @Column
  private String language;

  @RuleField(operators = {"none"}, name = "User Link")
  @FollowsRule
  @Column
  @OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
  private Set<UserDynamicLink> dynamicLinks;

  @ManyToOne(fetch = FetchType.LAZY)
  private CustomWorkflow customWorkflow;

  @OneToMany(cascade = CascadeType.REMOVE, mappedBy = "user")
  private Set<PasswordHistory> passwords;


  @NotAudited
  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  private List<SearchHistory> searchHistories = new ArrayList<>();

  @Column(columnDefinition = "boolean default false")
  private boolean isLockScreenEnabled;

  @Column(name = "lockScreenInactivityDuration")
  private Integer lockScreenInactivityDuration;
  @NotAudited
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
  private List<AIConversation> conversations;

  @Column
  @OneToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "ai_users__subsidiary",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "parameter_id")
  )
  private List<Parameter> subSidiary;


  @ManyToMany
  @JoinTable(
      name = "ai_users__user_subsidiary",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "parameter_id")
  )
  private List<SubsidiaryParmeter> userSubSidiary;

//  @Column(columnDefinition = "boolean default false")
//  private boolean oktaUserActive = false;

  public AIUser() {
    this.enabled = true;
    this.roles = new HashSet<Role>();
    this.followedContacts = new ArrayList<Contact>();
    this.passwords = new HashSet<>();
  }

  @Override
  public boolean isAccountNonExpired() {
    // TODO Auto-generated method stub
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return !this.locked;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    List<GrantedAuthority> userRoles = new ArrayList<GrantedAuthority>();
    for (Role role : this.roles) {
      userRoles.add(role);
      for (Operation operation : role.getOperations()) {
        if (!(userRoles.contains(operation))) {
          userRoles.add(operation);
        }
      }
    }
    return userRoles;
  }

  @Override
  public String getUsername() {
    return this.login;
  }

  public void updateProfile(AIUserProfileViewDto profile) {
    this.firstName = profile.getFirstName();
    this.lastName = profile.getLastName();
    this.login = profile.getLogin();
    this.language = profile.getLanguage();
  }

  @Deprecated
  public AIUserDto toAIUserDto(AIUser user) {
    AIUserDto userDto = new AIUserDto();
    if (user.getId() != null) {
      userDto.setId(user.getId());
    }
    if (user.getFirstName() != null) {
      userDto.setFirstName(user.getFirstName());
    }
    if (user.getLastName() != null) {
      userDto.setLastName(user.getLastName());
    }
    if (user.getEmail() != null) {
      userDto.setEmail(user.getEmail());
    }
    return userDto;
  }

  public String getFullName() {
    return this.firstName + " " + this.lastName;
  }

  public String getUniqueName() {
    return this.firstName + " " + this.lastName + "(" + this.email + ")";
  }

  @Deprecated
  public AIUserDto toAIUserDto() {
    AIUserDto userDto = new AIUserDto();
    userDto.setId(getId());
    userDto.setFirstName(getFirstName());
    userDto.setLastName(getLastName());
    userDto.setEmail(getEmail());
    return userDto;
  }


  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof AIUser)) {
      return false;
    }

    AIUser other = (AIUser) obj;

    if (this.id == null && other.getId() == null) {
      return false;
    }
    if (this.id == null || other.getId() == null) {
      return false;
    }

    return Objects.equals(this.id, other.getId());
  }

  @Override
  public int hashCode() {
    return this.id != null ? Objects.hash(this.id) : getClass().hashCode();
  }

  public boolean isInvestor() {
    boolean isInvesor = this.type.equals(AIUserTypeEnum.INVESTOR);
    // for (Role role : this.roles) {
    // if ("investor_portal_role".equalsIgnoreCase(role.getRole())) {
    // isInvesor = true;
    // break;
    // }
    // }
    return isInvesor;
  }

  public boolean isCompany() {
    boolean isCompany = this.type.equals(AIUserTypeEnum.COMPANY);
    return isCompany;
  }

  public void setCompany(Company company) {
    this.company = company;
  }

  public String constructFullName() {
    return this.getFirstName().concat(" ").concat(this.getLastName());
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("username")) {
      return getUsername();
    }
    if (mergeTag.getTagName().equals("fullName")) {
      return firstName.concat(" ").concat(lastName);
    }
    return "";
  }

  @Override
  public boolean isLockScreenEnabled() {
    return this.isLockScreenEnabled;
  }

  public PasswordHistory getActivePasswordHistory() {
    return passwords.stream().filter(PasswordHistory::isActive).findFirst().orElse(null);
  }
}
