package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.commons.DynamicTeam;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DynamicFundTeam implements DynamicTeam {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "TEAM_DEFINITION_ID")
  private TeamDefinition teamDefinition;

  @OneToMany(mappedBy = "dynamicFundTeam")
  private List<TeamMemberInstance> teamMembers;

  @OneToOne(mappedBy = "dynamicTeam")
  private Fund fund;

  public DynamicFundTeam() {
    this.teamMembers = new ArrayList<>();
  }

  @Override
  public List<TeamMemberInstance> getTeamMembers() {
    return teamMembers;
  }
}
