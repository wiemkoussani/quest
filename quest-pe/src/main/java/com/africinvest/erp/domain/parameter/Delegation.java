package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.enumerations.grantmanagement.DelegationGroupEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Delegation extends Location {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column(name = "`name`")
  private String name;

  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "governorate_id")
  private Governorate governorate;

  @Column(name = "latitude")
  private double latitude;

  @Column(name = "longitude")
  private double longitude;

  @Column
  private Integer sortRank;

  @Column
  private boolean regionalDevelopmentArea;

  @Column
  private DelegationGroupEnum delegationGroup;

  @Deprecated
  public DelegationDto toDelegationDto() {
    DelegationDto delegationDto = new DelegationDto();
    if (this.getId() != null) {
      delegationDto.setId(this.getId());
    }
    if (this.name != null) {
      delegationDto.setName(this.name);
    }
    if (this.longitude != 0) {
      delegationDto.setLongitude(this.longitude);
    }
    if (this.latitude != 0) {
      delegationDto.setLatitude(this.latitude);
    }
    delegationDto.setActive(this.isActive());
    delegationDto.setSortRank(this.sortRank);
    delegationDto.setRegionalDevelopmentArea(this.regionalDevelopmentArea);
    return delegationDto;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Delegation delegation) {
      if (delegation.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public Delegation() {
  }

  public Delegation(boolean active, String name, Integer sortRank) {
    this.active = active;
    this.name = name;
    this.sortRank = sortRank;
  }
}
