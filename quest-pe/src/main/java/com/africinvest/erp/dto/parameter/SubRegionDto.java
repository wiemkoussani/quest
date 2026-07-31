package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.SubRegion;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubRegionDto {

  private boolean active = true;

  private List<CountryDto> countries;

  private Long id;

  private String name;

  private Integer sortRank;

  public SubRegionDto() {
    this.countries = new ArrayList<CountryDto>();

  }

  @Deprecated
  public SubRegion toSubRegion() {
    SubRegion subRegion = new SubRegion();
    if (this.id != null) {
      subRegion.setId(this.id);
    }
    if (this.name != null) {
      subRegion.setName(this.name);
    }
    subRegion.setActive(this.isActive());
    subRegion.setSortRank(this.sortRank);
    return subRegion;
  }

}
