package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Country;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryDto {

  private boolean active = true;

  private List<GovernorateDto> governorates;

  private Long id;

  private String name;

  private double longitude;

  private double latitude;

  private Integer sortRank;

  public CountryDto(boolean active, List<GovernorateDto> governorates, Long id, String name,
      double longitude, double latitude, Integer sortRank) {
    this.active = active;
    this.governorates = governorates;
    this.id = id;
    this.name = name;
    this.longitude = longitude;
    this.latitude = latitude;
    this.sortRank = sortRank;
  }

  public CountryDto() {
    this.governorates = new ArrayList<GovernorateDto>();
  }


  @Deprecated
  public Country toCountry() {
    Country country = new Country();
    if (this.id != null) {
      country.setId(this.id);
    }
    if (this.name != null) {
      country.setName(this.name);
    }
    if (this.longitude != 0) {
      country.setLongitude(this.longitude);
    }
    if (this.latitude != 0) {
      country.setLatitude(this.latitude);
    }
    country.setActive(this.isActive());
    country.setSortRank(this.sortRank);
    return country;
  }
}
