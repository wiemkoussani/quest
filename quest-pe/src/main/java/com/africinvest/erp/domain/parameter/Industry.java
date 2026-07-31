package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.dto.dashboard.DashboardIndustryDto;
import com.africinvest.erp.dto.dashboard.DashboardSubIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.africinvest.erp.dto.parameter.SubIndustryDto;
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
@Table(name = "Industry")
@Audited
@Getter
@Setter
public class Industry extends GICS {

  private static Comparator<SubIndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @ManyToOne
  @JoinColumn(name = "groupIndustry_id")
  private GroupIndustry groupIndustry;
  @Column(name = "`name`")
  private String name;
  @Column
  private Integer sortRank;
  @JsonIgnore
  @OneToMany(targetEntity = SubIndustry.class, mappedBy = "industry")
  private List<SubIndustry> subIdustries = new ArrayList<SubIndustry>();

  public Industry() {
    this.subIdustries = new ArrayList<SubIndustry>();
  }

  @Deprecated
  public IndustryDto toIndustryDto() {
    IndustryDto industry = new IndustryDto();
    if (this.getId() != null) {
      industry.setId(this.getId());
    }
    if (this.name != null) {
      industry.setName(this.name);
    }
    if (this.subIdustries != null) {
      List<SubIndustryDto> list = new ArrayList<SubIndustryDto>();
      for (SubIndustry element : this.getSubIdustries()) {
        if (element.isActive()) {
          list.add(element.toSubIndustryDto());
        }
      }
      Collections.sort(list, paramComparator);
      industry.setSubIdustries(list);
    }
    industry.setActive(this.isActive());
    industry.setSortRank(this.sortRank);
    return industry;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Industry industry) {
      if (industry.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Deprecated
  public DashboardIndustryDto toDashboardIndustryDto() {
    DashboardIndustryDto industry = new DashboardIndustryDto();
    if (this.getId() != null) {
      industry.setId(this.getId());
    }
    if (this.name != null) {
      industry.setName(this.name);
    }
    if (this.subIdustries != null) {
      List<DashboardSubIndustryDto> list = new ArrayList<DashboardSubIndustryDto>();
      for (SubIndustry element : this.getSubIdustries()) {
        list.add(element.toDashboardSubIndustryDto());
      }
      industry.setNodes(list);
    }

    return industry;
  }
}
