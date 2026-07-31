package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.dto.dashboard.DashboardSubIndustryDto;
import com.africinvest.erp.dto.parameter.SubIndustryDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "SubIndustry")
@Audited
@Getter
@Setter
public class SubIndustry extends GICS {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active;

  @ManyToOne
  @JoinColumn(name = "industry_id")
  private Industry industry;

  @Column(name = "`name`")
  private String name;

  @Column
  private Integer sortRank;

  @Deprecated
  public SubIndustryDto toSubIndustryDto() {
    SubIndustryDto subIndustry = new SubIndustryDto();
    if (this.getId() != null) {
      subIndustry.setId(this.getId());
    }
    if (this.name != null) {
      subIndustry.setName(this.name);
    }
    subIndustry.setActive(this.isActive());
    subIndustry.setSortRank(this.sortRank);
    return subIndustry;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof SubIndustry sub) {
      if (sub.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Deprecated
  public DashboardSubIndustryDto toDashboardSubIndustryDto() {
    DashboardSubIndustryDto subIndustry = new DashboardSubIndustryDto();
    if (this.getId() != null) {
      subIndustry.setId(this.getId());
    }
    if (this.name != null) {
      subIndustry.setName(this.name);
    }

    return subIndustry;
  }

}
