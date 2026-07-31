package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TeamDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @OneToMany(cascade = CascadeType.REMOVE)
  @JoinColumn(name = "DEFINITION_ID")
  private List<TeamGroup> teamGroupList;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private TeamDefinitionMembershipEnum relatedTo;

  public TeamDefinition() {
    this.teamGroupList = new ArrayList<TeamGroup>();
  }
}
