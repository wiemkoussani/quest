package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.dto.loan.LocationDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
@NoArgsConstructor
public class Location {

  @Id
  @GeneratedValue(
      generator = "LocationSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "LocationSequence",
      allocationSize = 10
  )
  private Long id;
  @Column(name = "genericName")
  private String genericName;

  public Location(Long id) {
    this.id = id;
  }

  @Deprecated
  public LocationDto toLocationDto() {
    LocationDto locationDto = new LocationDto();
    if (this.id != null) {
      locationDto.setId(this.id);
    }
    if (this instanceof Region region) {
      locationDto.setName(region.getName());
    }

    if (this instanceof SubRegion region) {
      SubRegion sr = region;
      locationDto.setName(sr.getName());
      locationDto.setParent(sr.getRegion().toLocationDto());
    }
    if (this instanceof Country country) {
      locationDto.setName(country.getName());
      locationDto.setParent(country.getSubRegion().toLocationDto());
      locationDto.setLongitude(country.getLongitude());
      locationDto.setLatitude(country.getLatitude());
    }

    if (this instanceof Governorate govr) {
      locationDto.setName(govr.getName());
      locationDto.setParent(govr.getCountry().toLocationDto());
      locationDto.setLongitude(govr.getLongitude());
      locationDto.setLatitude(govr.getLatitude());
    }

    if (this instanceof Delegation delegation) {
      locationDto.setName(delegation.getName());
      locationDto.setParent(delegation.getGovernorate().toLocationDto());
      locationDto.setLongitude(delegation.getLongitude());
      locationDto.setLatitude(delegation.getLatitude());
      locationDto.setRegionalDevelopmentArea(delegation.isRegionalDevelopmentArea());
    }
    return locationDto;
  }
}
