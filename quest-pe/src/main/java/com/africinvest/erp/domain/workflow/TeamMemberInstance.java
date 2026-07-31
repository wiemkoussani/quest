package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TeamMemberInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  @JoinColumn(name = "AI_USER_ID")
  private AIUser concreteUser;

  @Column
  private String concreteUserGhost;

  @ManyToOne
  @JoinColumn(name = "TEAM_MEMBER_ID")
  private TeamMember teamMember;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "DYNAMIC_DEAL_TEAM_ID")
  private DynamicDealTeam dynamicDealTeam;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "DYNAMIC_FUND_TEAM_ID")
  private DynamicFundTeam dynamicFundTeam;


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TeamMemberInstance that = (TeamMemberInstance) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
