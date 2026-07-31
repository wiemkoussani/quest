package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.dto.parameter.GovernorateDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Governorate extends Location {

  private static Comparator<DelegationDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active;
  @JsonIgnore
  @OneToMany(targetEntity = Delegation.class, mappedBy = "governorate", orphanRemoval = true)
  private List<Delegation> delegations;
  @Column(name = "`name`")
  private String name;
  @Column(name = "latitude")
  private double latitude;
  @Column(name = "longitude")
  private double longitude;
  @Column
  private Integer sortRank;
  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "country_id")
  private Country country;

  public Governorate() {
    this.delegations = new ArrayList<Delegation>();
  }

  @Deprecated
  public GovernorateDto toGovernorateDto() {
    GovernorateDto governorateDto = new GovernorateDto();
    if (this.getId() != null) {
      governorateDto.setId(this.getId());
    }
    if (this.name != null) {
      governorateDto.setName(this.name);
    }
    if (this.delegations != null) {
      List<DelegationDto> list = new ArrayList<DelegationDto>();
      for (Delegation element : this.delegations) {
        list.add(element.toDelegationDto());
      }
      Collections.sort(list, paramComparator);
      governorateDto.setDelegations(list);
    }
    governorateDto.setActive(this.isActive());
    governorateDto.setSortRank(this.sortRank);
    return governorateDto;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Country country) {
      if (country.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }
}
