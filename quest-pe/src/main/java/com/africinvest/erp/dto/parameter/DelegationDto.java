package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.enumerations.grantmanagement.DelegationGroupEnum;
import com.africinvest.erp.enumerations.grantmanagement.DelegationGroupEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DelegationDto {

  private boolean active = true;

  private Long id;

  private String name;

  private Integer sortRank;

  private double longitude;

  private double latitude;

  private boolean regionalDevelopmentArea;

  private DelegationGroupEnum delegationGroup;

  @Deprecated
  public Delegation toDelegation() {
    Delegation delegation = new Delegation();
    if (this.id != null) {
      delegation.setId(this.id);
    }
    if (this.name != null) {
      delegation.setName(this.name);
    }
    if (this.longitude != 0) {
      delegation.setLongitude(this.longitude);
    }
    if (this.latitude != 0) {
      delegation.setLatitude(this.latitude);
    }
    delegation.setActive(this.isActive());
    delegation.setSortRank(this.sortRank);
    delegation.setRegionalDevelopmentArea(this.regionalDevelopmentArea);
    return delegation;
  }
}
