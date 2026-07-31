package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public class GrantTeam {


  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "GRANT_TEAM_INVESTMENT_SUPPORT_MANAGER", joinColumns = @JoinColumn(name = "GRANT_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INVESTMENT_SUPPORT_MANAGER_ID", referencedColumnName = "id"))
  private Set<AIUser> investmentSupportManager = new HashSet<>();

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "GRANT_TEAM_FINANCIAL_DIRECTOR", joinColumns = @JoinColumn(name = "GRANT_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "FINANCIAL_DIRECTOR_ID", referencedColumnName = "id"))
  private Set<AIUser> financialDirector = new HashSet<>();

  @ManyToOne
  private AIUser generalDirector;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
}
