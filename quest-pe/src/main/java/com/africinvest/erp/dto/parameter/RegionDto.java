package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Region;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegionDto {

  private boolean active;

  private Long id;

  private String name;

  private List<SubRegionDto> subRegions;

  private Integer sortRank;

  public RegionDto() {
    this.active = true;
  }

  @Deprecated
  public Region toRegion() {
    Region region = new Region();
    if (this.id != null) {
      region.setId(this.id);
    }
    if (this.name != null) {
      region.setName(this.name);
    }
    region.setActive(this.isActive());
    region.setSortRank(this.sortRank);
    return region;

  }

}
