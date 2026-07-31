package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.parameter.Sector;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardSectorDto {

  private List<DashboardGroupIndustryDto> nodes;

  private Long id;

  private String name;

  @Deprecated
  public Sector toSector() {
    Sector sector = new Sector();
    if (this.id != null) {
      sector.setId(this.id);
    }
    if (this.name != null) {
      sector.setName(this.name);
    }

    return sector;
  }
}
