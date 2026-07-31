package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.DisplayConfig;
import com.africinvest.erp.dto.parameter.DisplayConfigDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {DashboardLayoutMapper.class})

public interface DisplayConfigMapper {


  DisplayConfig displayConfigDtoToDisplayConfig(DisplayConfigDto displayConfigDto);


  DisplayConfigDto displayConfigToDisplayConfigDto(DisplayConfig displayConfig);

}
