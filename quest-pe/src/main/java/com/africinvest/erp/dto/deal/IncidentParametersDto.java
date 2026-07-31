package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IncidentParametersDto {

  private List<ParameterDto> incidentsSeverities;

  private List<ParameterDto> typesOfIncidents;

  public IncidentParametersDto() {
    this.incidentsSeverities = new ArrayList<ParameterDto>();
    this.typesOfIncidents = new ArrayList<ParameterDto>();
  }
}
