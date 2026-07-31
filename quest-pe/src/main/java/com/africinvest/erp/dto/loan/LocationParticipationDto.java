package com.africinvest.erp.dto.loan;

import com.africinvest.erp.domain.commons.LocationParticipation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationParticipationDto {

  private Long id;

  private LocationDto locationDto;

  private float percent;

  public LocationParticipationDto() {
    this.locationDto = new LocationDto();
  }

  @Deprecated
  public LocationParticipation toLocationParticipation() {
    LocationParticipation locationParticipation = new LocationParticipation();
    if (this.id != null) {
      locationParticipation.setId(this.id);
    }
    locationParticipation.setLocation(this.locationDto.toLocation());
    locationParticipation.setPercent(this.percent);

    return locationParticipation;

  }

}
