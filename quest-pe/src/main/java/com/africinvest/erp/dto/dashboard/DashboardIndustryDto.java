package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.parameter.Industry;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardIndustryDto {

  private Long id;

  private String name;

  private List<DashboardSubIndustryDto> nodes;

  @Deprecated
  public Industry toIndustry() {
    Industry industry = new Industry();
    if (this.id != null) {
      industry.setId(this.id);
    }
    if (this.name != null) {
      industry.setName(this.name);
    }

    return industry;
  }
}
