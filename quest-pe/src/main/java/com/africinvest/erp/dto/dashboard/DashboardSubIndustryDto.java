package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.parameter.SubIndustry;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardSubIndustryDto {

  private Long id;

  private String name;

  @Deprecated
  public SubIndustry toSubIndustry() {
    SubIndustry subIndustry = new SubIndustry();
    if (this.id != null) {
      subIndustry.setId(this.id);
    }
    if (this.name != null) {
      subIndustry.setName(this.name);
    }

    return subIndustry;
  }
}
