package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.SubIndustry;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubIndustryDto {

  private boolean active;

  private Long id;

  private String name;

  private Integer sortRank;

  public SubIndustryDto() {
    this.active = true;
  }

  @Deprecated
  public SubIndustry toSubIndustry() {
    SubIndustry subIndustry = new SubIndustry();
    if (this.id != null) {
      subIndustry.setId(this.id);
    }
    if (this.name != null) {
      subIndustry.setName(this.name);
    }
    subIndustry.setActive(this.isActive());
    subIndustry.setSortRank(this.sortRank);
    return subIndustry;
  }

}
