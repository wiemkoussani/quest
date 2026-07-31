package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.workflow.TeamMember;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.envers.Audited;

@Entity
@Audited
public class UserProfile {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private String description;

  @ManyToMany
  @JoinTable(name = "USER_PROFILE_TEAM_MEMBER", joinColumns = @JoinColumn(name = "USER_PROFILE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "TEAM_MEMBER_ID", referencedColumnName = "id"))
  private List<TeamMember> roles;

  public UserProfile() {
    this.roles = new ArrayList<>();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public List<TeamMember> getRoles() {
    return roles;
  }

  public void setRoles(List<TeamMember> roles) {
    this.roles = roles;
  }

  public void addRole(TeamMember role) {
    this.roles.add(role);
  }
}
