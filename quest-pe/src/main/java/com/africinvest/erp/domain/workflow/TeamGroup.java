package com.africinvest.erp.domain.workflow;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TeamGroup {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @ManyToMany(cascade = CascadeType.ALL)
  @JoinTable(
      name = "TeamGroup_TeamMember",
      joinColumns = @JoinColumn(name = "TEAM_GROUP_ID"),
      inverseJoinColumns = @JoinColumn(name = "TEAM_MEMBER_ID"))
  private Set<TeamMember> teamMemberList;

  public TeamGroup() {
    this.teamMemberList = new HashSet<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TeamGroup teamGroup = (TeamGroup) o;
    return id.equals(teamGroup.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
