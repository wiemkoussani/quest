package com.africinvest.erp.domain.commons;

import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.utils.annotations.RuleEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@RuleEntity(comparisonFields = {"percent", "sector"}, show = false)
@Entity
@Audited
@Getter
@Setter
public class GICSParticipation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private float percent;

  @ManyToOne
  private GICS sector;

  @Deprecated
  public GICSParticipationDto toGICSParticipationDto() {
    GICSParticipationDto sectorParticipationDto = new GICSParticipationDto();
    if (this.id != null) {
      sectorParticipationDto.setId(this.id);
    }
    sectorParticipationDto.setPercent(this.percent);
    sectorParticipationDto.setSectorDto(this.sector.toGICSDto());
    return sectorParticipationDto;
  }

}
