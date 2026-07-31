package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.SubIndustry;
import com.africinvest.erp.dto.dashboard.DashboardSubIndustryDto;
import com.africinvest.erp.dto.parameter.SubIndustryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class})
public interface SubIndustryMapper {

  @Mapping(target = "name", source = "subIndustry", qualifiedByName = "getNameOrGenericName")
  SubIndustryDto subIndustryToSubIndustryDto(SubIndustry subIndustry);

  SubIndustry subIndustryDtoToSubIndustry(SubIndustryDto subIndustryDto);

  DashboardSubIndustryDto subIndustryToDashboardSubIndustryDto(SubIndustry subIndustry);

  SubIndustry dashboardSubIndustryDtoToSubIndustry(DashboardSubIndustryDto dashboardSubIndustryDto);


}
