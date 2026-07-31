package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.commons.GICSParticipation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GICSParticipationDto {

  private Long id;

  private GICSDto sectorDto;

  private float percent;

  public GICSParticipationDto() {
  }

  public GICSParticipationDto(long sectorId, float percent) {
    this.sectorDto = new GICSDto();
    this.sectorDto.setId(sectorId);
    this.percent = percent;
  }

  @Deprecated
  public GICSParticipation toGICSParticipation() {
    GICSParticipation sector = new GICSParticipation();

    if (this.id != null) {
      sector.setId(this.id);
    }
    sector.setPercent(this.percent);
    sector.setSector(this.sectorDto.toGICS());

    return sector;
  }

}
