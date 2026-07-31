package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.Incident;
import com.africinvest.erp.dto.deal.IncidentDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})

public interface IncidentMapper {


  IncidentDto incidentToIncidentDto(Incident incident);


  Incident incidentDtoToIncident(IncidentDto incidentDto);
}
