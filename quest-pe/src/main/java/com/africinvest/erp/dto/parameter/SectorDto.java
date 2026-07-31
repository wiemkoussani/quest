package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Sector;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SectorDto {

  private boolean active = true;

  private List<GroupIndustryDto> groupIdustries;

  private Long id;

  private String name;

  private String value;


  private Integer sortRank;

  public SectorDto() {
    this.active = true;
  }

  @Deprecated
  public Sector toSector() {
    Sector sector = new Sector();
    if (this.id != null) {
      sector.setId(this.id);
    }
    if (this.value != null) {
      sector.setName(this.value);
    }
    if (this.name != null) {
      sector.setName(this.name);
    }
    sector.setActive(this.isActive());
    sector.setSortRank(this.sortRank);
    return sector;
  }
}
