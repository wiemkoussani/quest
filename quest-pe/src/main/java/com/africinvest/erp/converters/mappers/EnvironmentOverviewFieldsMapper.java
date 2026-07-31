package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface EnvironmentOverviewFieldsMapper {
    EnvironmentOverviewFieldsDto overviewFieldsEnvironmentToOverviewFieldsEnvironmentDto(EnvironmentOverviewFields overviewFieldsEnvironment);
    EnvironmentOverviewFields overviewFieldsEnvironmentDtoToOverviewFieldsEnvironment(EnvironmentOverviewFieldsDto overviewFieldsEnvironmentDto);

    List<EnvironmentOverviewFields> environmentOverviewFieldsListDtoToEnvironmentOverviewFieldsList (List<EnvironmentOverviewFieldsDto>environmentOverviewFieldsDtos);

    List<EnvironmentOverviewFieldsDto> environmentOverviewFieldsListToEnvironmentOverviewFieldsListDto (List<EnvironmentOverviewFieldsDto>environmentOverviewFieldsDtos);
}
