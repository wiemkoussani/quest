package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.TeamMemberType;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TeamMember {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TeamMemberType type;

  @Column
  private Boolean boardMember;

  @Column
  private Boolean investmentTeamMember;

  @ManyToMany(mappedBy = "teamMemberList")
  private Set<TeamGroup> teamGroupList;

  @ManyToMany(targetEntity = Parameter.class)
  private List<Parameter> positions;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, mappedBy = "teamMember")
  private Set<TeamMemberInstance> teamMemberInstances;

  public TeamMember() {
    this.teamGroupList = new HashSet<>();
    this.positions = new ArrayList<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TeamMember)) {
      return false;
    }
    TeamMember that = (TeamMember) o;
    return Objects.equals(getId(), that.getId()) && Objects.equals(getType(), that.getType()) && Objects.equals(getLabel(), that.getLabel())
        && Objects.equals(getBoardMember(), that.getBoardMember()) && Objects.equals(getInvestmentTeamMember(),
        that.getInvestmentTeamMember())
        && Objects.equals(getPositions(), that.getPositions());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }

}
