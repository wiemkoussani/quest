package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntityParticipationOverallSimulationDto {

  private String name;

  private Double grossIrr;

  private float overallCostMultiple;

  private EntityParticipationSimulationDto entityParticipationSimulationDto;

  private List<EntityParticipationOverallSimulationDto> nodes;

  public EntityParticipationOverallSimulationDto(GICSDto gicsDto, Double grossIrr,
      float overallCostMultiple,
      EntityParticipationSimulationDto entityParticipationSimulationDto) {
    this();
    this.name = gicsDto.getName();
    this.grossIrr = grossIrr;
    this.overallCostMultiple = overallCostMultiple;
    this.entityParticipationSimulationDto = new EntityParticipationSimulationDto();
    this.entityParticipationSimulationDto.setName(gicsDto.getParent().getName());
    this.entityParticipationSimulationDto.addToSimulation(entityParticipationSimulationDto);
  }

  public EntityParticipationOverallSimulationDto(LocationDto gicsDto, Double grossIrr,
      float overallCostMultiple,
      EntityParticipationSimulationDto entityParticipationSimulationDto) {
    this();
    this.name = gicsDto.getName();
    this.grossIrr = grossIrr;
    this.overallCostMultiple = overallCostMultiple;
    this.entityParticipationSimulationDto = new EntityParticipationSimulationDto();
    this.entityParticipationSimulationDto.setName(gicsDto.getParent().getName());
    this.entityParticipationSimulationDto.addToSimulation(entityParticipationSimulationDto);
  }

  public EntityParticipationOverallSimulationDto(String name,
      EntityParticipationSimulationDto entityParticipationSimulationDto) {
    this();
    this.name = name;
    this.entityParticipationSimulationDto = entityParticipationSimulationDto;
  }

  public EntityParticipationOverallSimulationDto() {
    this.nodes = new ArrayList<EntityParticipationOverallSimulationDto>();
  }

  public void addToNodes(EntityParticipationOverallSimulationDto node) {
    this.nodes.add(node);
  }

}
