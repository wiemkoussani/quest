package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "Office")
@Audited
@Getter
@Setter
public class Office {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "officeName")
  private String officeName;

  @Column
  private Integer sortRank;

  @OneToMany
  private List<TeamMemberInstance> defaultTeamMembers;

  public Office() {
    this.defaultTeamMembers = new ArrayList<>();
  }
  /*
   * public OfficeDto toOfficeDto() { OfficeDto office = new OfficeDto(); if
   * (this.id != null) office.setId(this.id); if (this.officeName != null)
   * office.setOfficeName(this.officeName);
   *
   * office.setActive(this.isActive()); return office;
   *
   * }
   */

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Office office) {
      if (office.id.equals(this.id)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

}
