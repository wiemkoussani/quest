package com.africinvest.erp.dto.loan;

import com.africinvest.erp.domain.commons.Location;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

import java.util.ArrayDeque;
import java.util.Deque;

@Getter
@Setter
public class LocationDto {

  @DiffIgnore
  private Long id;

  private String name;

  @DiffIgnore
  private LocationDto parent;
  private double longitude;
  private double latitude;
  private boolean regionalDevelopmentArea;
  private String country;

  public LocationDto() {
  }

  public LocationDto(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  public LocationDto rootParent() {
    LocationDto parent = this;
    while (parent.getParent() != null) {
      parent = parent.getParent();
    }
    return parent;
  }

  public Deque<LocationDto> ancestorsDeque() {
    Deque<LocationDto> locationDtos = new ArrayDeque<LocationDto>();
    LocationDto element = this;
    while (element != null) {
      locationDtos.addFirst(element);
      element = element.getParent();
    }
    return locationDtos;
  }

  @Override
  public boolean equals(Object obj) {
    boolean equal = false;
    if (obj != null && obj.getClass().equals(this.getClass()) && this.id.equals(
        ((LocationDto) obj).getId())) {
      equal = true;
    }
    return equal;
  }

  @Override
  public int hashCode() {
    int hash = this.id.intValue() + (name != null ? name.length() : 0);
    return hash;
  }

  @Deprecated
  public Location toLocation() {
    Location location = new Location();
    if (this.id != null) {
      location.setId(this.id);
    }
    return location;
  }

}
