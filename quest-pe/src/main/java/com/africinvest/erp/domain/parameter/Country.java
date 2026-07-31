package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.CountryDto;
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
@Table(name = "Country")
@Audited
@Getter
@Setter
public class Country extends Location {

  private static Comparator<GovernorateDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @Column(name = "`name`")
  private String name;
  @JsonIgnore
  @OneToMany(targetEntity = Governorate.class, mappedBy = "country", orphanRemoval = true)
  private List<Governorate> governorates;
  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "subRegion_id")
  private SubRegion subRegion;
  @Column(name = "latitude")
  private double latitude;
  @Column(name = "longitude")
  private double longitude;
  @Column
  private Integer sortRank;

  public Country() {
    this.governorates = new ArrayList<Governorate>();
  }

  @Deprecated
  public CountryDto toCountryDto() {
    CountryDto countryDto = new CountryDto();
    if (this.getId() != null) {
      countryDto.setId(this.getId());
    }
    if (this.name != null) {
      countryDto.setName(this.name);
    }
    if (this.longitude != 0) {
      countryDto.setLongitude(this.longitude);
    }
    if (this.latitude != 0) {
      countryDto.setLatitude(this.latitude);
    }
    if (this.governorates != null) {
      List<GovernorateDto> list = new ArrayList<GovernorateDto>();
      for (Governorate element : this.governorates) {
        list.add(element.toGovernorateDto());
      }
      Collections.sort(list, paramComparator);
      countryDto.setGovernorates(list);
    }
    countryDto.setActive(this.isActive());
    countryDto.setSortRank(this.sortRank);
    return countryDto;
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
