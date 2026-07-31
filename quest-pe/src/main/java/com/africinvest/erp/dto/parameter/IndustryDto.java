package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Industry;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IndustryDto {

  private boolean active;

  private Long id;

  private String name;

  private List<SubIndustryDto> subIdustries;

  private Integer sortRank;

  public IndustryDto() {
    this.active = true;
  }

  @Deprecated
  public Industry toIndustry() {
    Industry industry = new Industry();
    if (this.id != null) {
      industry.setId(this.id);
    }
    if (this.name != null) {
      industry.setName(this.name);
    }
    industry.setActive(this.isActive());
    industry.setSortRank(this.sortRank);
    return industry;
  }
}
