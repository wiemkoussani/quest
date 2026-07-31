package com.africinvest.erp.converters.mappers.config;

import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueCheckStrategy;

@MapperConfig(
    componentModel = "spring",
    nullValueCheckStrategy = NullValueCheckStrategy.ON_IMPLICIT_CONVERSION,
    disableSubMappingMethodsGeneration = true
)
public interface GlobalMapperConfig {

}
