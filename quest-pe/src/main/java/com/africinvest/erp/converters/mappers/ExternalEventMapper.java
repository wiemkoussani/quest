package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface ExternalEventMapper {


  ExternalEventDto externalEventToExternalEventDto(ExternalEvent externalEvent);


  ExternalEvent externalEventDtoToExternalEvent(ExternalEventDto externalEventDto);


}
