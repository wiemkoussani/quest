package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.erp.service.quartzMail.IMailReceiver;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
@Audited
@Getter
@Setter
public class InvestorPortalUser implements IMailReceiver, UserDetails, Serializable, MergeMailingTagReplacement {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;

  @Column
  private Date creationDate;
  @Column
  private boolean disabled;
  @Column
  private String email;
  @Column
  private Boolean enabled;

  @Column(name = "firstName")
  private String firstName;

  @OneToOne
  private Document image;

  @ManyToOne
  private Investor investor;

  @ManyToMany(targetEntity = Investor.class, fetch = FetchType.LAZY)
  @JoinTable(
      name = "IPUSER_INVESTORS",
      joinColumns = @JoinColumn(name = "IPUSER_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"))
  private Set<Investor> investors = new HashSet<>();

  @Column(name = "lastName")
  private String lastName;

  @Column
  private String login;

  @Column
  private boolean locked;

  @Column
  private Integer nbFailed = 0;

  @Column
  private String password;

  @ManyToMany(fetch = FetchType.LAZY)
  private Set<Role> roles;

  @Column
  private Date timeFailed;

  @Column
  private boolean mustChangedPassword;

  @Column
  @NotAudited
  private Date lastLoginDate;

  @Column
  private Date temporaryAccessBeginDate;

  @Column
  private Date temporaryAccessEndDate;

  @Column
  private Boolean hasTemporaryAccess;

  @Column
  private PasswordStatusEnum passwordStatus;

  @Column
  private UserAccountStatusEnum accountStatus;

  public InvestorPortalUser() {
    this.enabled = true;
    this.roles = new HashSet<>();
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
  public boolean isEnabled() {
    return this.enabled;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    // TODO Auto-generated method stub
    List<GrantedAuthority> userRoles = new ArrayList<>();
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

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof InvestorPortalUser user) {
      return (this.id.equals(user.getId()));
    }
    return false;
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
      return constructFullName();
    }
    return "";
  }
}
