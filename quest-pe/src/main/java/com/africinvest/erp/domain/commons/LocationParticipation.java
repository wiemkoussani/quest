package com.africinvest.erp.domain.commons;

import com.africinvest.erp.dto.loan.LocationParticipationDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class LocationParticipation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private float percent;

  @ManyToOne
  private Location location;

  @Deprecated
  public LocationParticipationDto toLocationParticipationDto() {
    LocationParticipationDto locationParticipationDto = new LocationParticipationDto();
    if (this.id != null) {
      locationParticipationDto.setId(this.id);
    }

    locationParticipationDto.setLocationDto(this.location.toLocationDto());
    locationParticipationDto.setPercent(this.percent);

    return locationParticipationDto;
  }

}
