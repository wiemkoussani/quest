package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Governorate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GovernorateDto {

  private boolean active = true;

  private List<DelegationDto> delegations;

  private Long id;

  private String name;

  private Integer sortRank;

  public GovernorateDto() {
    this.delegations = new ArrayList<DelegationDto>();
  }

  @Deprecated
  public Governorate toGovernorate() {
    Governorate governorate = new Governorate();
    if (this.id != null) {
      governorate.setId(this.id);
    }
    if (this.name != null) {
      governorate.setName(this.name);
    }
    governorate.setActive(this.isActive());
    governorate.setSortRank(this.sortRank);
    return governorate;
  }
}
