package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.erp.service.quartzMail.IMailReceiver;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
@Audited
@Getter
@Setter
public class CompanyPortalUser implements IMailReceiver, UserDetails, Serializable, MergeMailingTagReplacement, LockScreenAware {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;

  @Column
  private String firstName;

  @Column
  private String lastName;

  @Column
  private String login;

  @Column
  private Date creationDate;

  @Column
  private boolean disabled;

  @Column
  private String email;

  @Column
  private boolean enabled;

  @Column
  private boolean locked;

  @Column
  private Integer nbFailed = 0;

  @Column
  private String password;

  @Column
  private Date timeFailed;

  @Column
  private boolean mustChangedPassword;

  @ManyToMany(fetch = FetchType.LAZY)
  private Set<Role> roles;

  @ManyToOne
  private Company company;

  public CompanyPortalUser() {
    this.enabled = true;
    this.roles = new HashSet<Role>();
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
    return login;
  }

  @Override
  public boolean isAccountNonExpired() {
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
    return false;
  }
}
