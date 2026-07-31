package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardGroupIndustryDto {

  private Long id;

  private List<DashboardIndustryDto> nodes;

  private String name;

  @Deprecated
  public GroupIndustry toGroupIndustry() {
    GroupIndustry grouIndustry = new GroupIndustry();
    if (this.id != null) {
      grouIndustry.setId(this.id);
    }
    if (this.name != null) {
      grouIndustry.setName(this.name);
    }

    return grouIndustry;
  }
}
