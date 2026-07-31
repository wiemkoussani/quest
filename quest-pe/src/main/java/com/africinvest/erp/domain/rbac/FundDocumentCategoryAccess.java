package com.africinvest.erp.domain.rbac;

import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FundDocumentCategoryAccess {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @OneToOne
  private EdmCategory category;

  @ManyToMany()
  private List<Role> roles;

  @ManyToMany()
  @JoinTable(name = "FundDocumentCategoryAccess_whiteListUsers", joinColumns = @JoinColumn(name = "FundDocumentCategoryAccess_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "whiteListUsers_id", referencedColumnName = "id"))
  private List<AIUser> whiteListUsers = new ArrayList<>();

  @ManyToMany()
  @JoinTable(name = "FundDocumentCategoryAccess_blackListUsers", joinColumns = @JoinColumn(name = "FundDocumentCategoryAccess_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "blackListUsers_id", referencedColumnName = "id"))
  private List<AIUser> blackListUsers = new ArrayList<>();

  @ManyToMany()
  @JoinTable(name = "FundDocumentCategoryAccess_authorizedUsers", joinColumns = @JoinColumn(name = "FundDocumentCategoryAccess_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "authorizedUsers_id", referencedColumnName = "id"))
  private List<AIUser> authorizedUsers = new ArrayList<>();

  public void addRole(Role role) {
    this.roles.add(role);
  }
}
