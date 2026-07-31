package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.dto.dashboard.DashboardGroupIndustryDto;
import com.africinvest.erp.dto.dashboard.DashboardSectorDto;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "Sector")
@Audited
@Getter
@Setter
public class Sector extends GICS {

  private static Comparator<GroupIndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @JsonIgnore
  @OneToMany(targetEntity = GroupIndustry.class, mappedBy = "sector")
  private List<GroupIndustry> groupIdustries;
  @Column(name = "`name`")
  private String name;
  @Column
  private Integer sortRank;

  public Sector() {
    this.groupIdustries = new ArrayList<GroupIndustry>();
  }

  @Deprecated
  public SectorDto toSectorDto() {
    SectorDto sector = new SectorDto();
    if (this.getId() != null) {
      sector.setId(this.getId());
    }
    if (this.name != null) {
      sector.setName(this.name);
    }
    if (this.groupIdustries != null) {
      List<GroupIndustryDto> list = new ArrayList<GroupIndustryDto>();
      for (GroupIndustry element : this.groupIdustries) {
        if (element.isActive()) {
          list.add(element.toGroupIndustryDto());
        }
      }
      Collections.sort(list, paramComparator);
      sector.setGroupIdustries(list);
    }
    sector.setActive(this.isActive());
    sector.setSortRank(this.sortRank);
    return sector;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Sector sector) {
      if (sector.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Deprecated
  public DashboardSectorDto toDashboardSectorDto() {
    DashboardSectorDto sector = new DashboardSectorDto();
    if (this.getId() != null) {
      sector.setId(this.getId());
    }
    if (this.name != null) {
      sector.setName(this.name);
    }
    if (this.groupIdustries != null) {
      List<DashboardGroupIndustryDto> list = new ArrayList<DashboardGroupIndustryDto>();
      for (GroupIndustry element : this.groupIdustries) {
        list.add(element.toDashboardGroupIndustryDto());
      }
      sector.setNodes(list);
    }

    return sector;
  }

}
