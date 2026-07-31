package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.dto.parameter.EnvironmentFieldsDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface EnvironmentFieldsMapper {
    EnvironmentFieldsDto fieldsEnvironmentToFieldsEnvironmentDto(EnvironmentFields fieldsEnvironment);
    EnvironmentFields fieldsEnvironmentDtoToFieldsEnvironment(EnvironmentFieldsDto fieldsEnvironmentDto);
    List<EnvironmentFieldsDto> fieldsEnvironmentListToFieldsEnvironmentListDto(List<EnvironmentFields> fieldsEnvironments);

}
