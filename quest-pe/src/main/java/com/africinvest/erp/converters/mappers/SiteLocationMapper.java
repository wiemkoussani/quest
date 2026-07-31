package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.SiteLocation;
import com.africinvest.erp.dto.esg.SiteLocationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})
public interface SiteLocationMapper {

  SiteLocation siteLocationDtoToSiteLocation(SiteLocationDto siteLocationDto);

  SiteLocationDto siteLocationToSiteLocationDto(SiteLocation siteLocation);
}
