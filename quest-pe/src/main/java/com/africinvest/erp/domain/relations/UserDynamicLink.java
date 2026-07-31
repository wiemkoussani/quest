package com.africinvest.erp.domain.relations;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.dto.relations.UserLinkTypeScopeEnum;
import com.africinvest.utils.annotations.EnumField;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@RuleEntity(show = false)
public class UserDynamicLink extends GenericDynamicLink {

  @RuleField
  @ManyToOne
  private Deal deal;

  @FollowsRule
  @RuleField
  @ManyToOne
  private Fund fund;

  @ManyToOne
  private AIUser user;

  @RuleField
  private String subType;

  @OneToOne
  @JoinColumn(name = "team_member_id")
  private TeamMember teamMember;

  @OneToOne
  @JoinColumn(name = "team_group_id")
  private TeamGroup teamGroup;

  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private UserLinkTypeScopeEnum linkScopeType;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    UserDynamicLink that = (UserDynamicLink) o;
    return Objects.equals(deal, that.deal) && Objects.equals(fund, that.fund) && Objects.equals(user, that.user) && Objects.equals(
        teamMember, that.teamMember) && linkScopeType == that.linkScopeType;
  }

  @Override
  public int hashCode() {
    return Objects.hash(deal, fund, user, teamMember, linkScopeType);
  }

  public void setTeamMember(TeamMember teamMember) {
    this.teamMember = teamMember;
    this.updateLinkSubType();
  }

  public void updateLinkSubType() {
    this.subType = getLinkSubType();
  }

  public String getLinkSubType() {
    String linkSubType = "";
    if (teamMember != null) {
      if (teamGroup != null) {
        linkSubType = teamGroup.getLabel() + " - ";
      }
      linkSubType += teamMember.getLabel();
    }

    return linkSubType;
  }


}
