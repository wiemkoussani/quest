package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.dto.dashboard.DashboardGroupIndustryDto;
import com.africinvest.erp.dto.dashboard.DashboardIndustryDto;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "GroupIndustry")
@Audited
@Getter
@Setter
public class GroupIndustry extends GICS {

  private static Comparator<IndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @JsonIgnore
  @OneToMany(targetEntity = Industry.class, mappedBy = "groupIndustry")
  private List<Industry> industries;
  @Column(name = "`name`")
  private String name;
  @ManyToOne
  @JoinColumn(name = "sector_id")
  private Sector sector;
  @Column
  private Integer sortRank;

  public GroupIndustry() {
    this.industries = new ArrayList<Industry>();
  }

  @Deprecated
  public GroupIndustryDto toGroupIndustryDto() {
    GroupIndustryDto grouIndustry = new GroupIndustryDto();
    if (this.getId() != null) {
      grouIndustry.setId(this.getId());
    }
    if (this.name != null) {
      grouIndustry.setName(this.name);
    }
    if (this.industries != null) {
      List<IndustryDto> list = new ArrayList<IndustryDto>();
      for (Industry element : this.getIndustries()) {
        if (element.isActive()) {
          list.add(element.toIndustryDto());
        }
      }
      Collections.sort(list, paramComparator);
      grouIndustry.setIndustries(list);
    }
    grouIndustry.setActive(this.isActive());
    grouIndustry.setSortRank(this.sortRank);
    return grouIndustry;

  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof GroupIndustry group) {
      if (group.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Deprecated
  public DashboardGroupIndustryDto toDashboardGroupIndustryDto() {
    DashboardGroupIndustryDto grouIndustry = new DashboardGroupIndustryDto();
    if (this.getId() != null) {
      grouIndustry.setId(this.getId());
    }
    if (this.name != null) {
      grouIndustry.setName(this.name);
    }
    if (this.industries != null) {
      List<DashboardIndustryDto> list = new ArrayList<DashboardIndustryDto>();
      for (Industry element : this.getIndustries()) {
        list.add(element.toDashboardIndustryDto());
      }
      grouIndustry.setNodes(list);
    }

    return grouIndustry;

  }

}
