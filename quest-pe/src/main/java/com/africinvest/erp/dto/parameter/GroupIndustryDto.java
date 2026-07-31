package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GroupIndustryDto {

  private boolean active;

  private Long id;

  private List<IndustryDto> industries;

  private String name;

  private Integer sortRank;

  public GroupIndustryDto() {
    this.active = true;
  }

  @Deprecated
  public GroupIndustry toGroupIndustry() {
    GroupIndustry grouIndustry = new GroupIndustry();
    if (this.id != null) {
      grouIndustry.setId(this.id);
    }
    if (this.name != null) {
      grouIndustry.setName(this.name);
    }
    grouIndustry.setActive(this.isActive());
    grouIndustry.setSortRank(this.sortRank);
    return grouIndustry;
  }

}
