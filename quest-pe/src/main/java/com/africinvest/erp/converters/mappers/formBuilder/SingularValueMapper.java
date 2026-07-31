package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.SingularValue;
import com.africinvest.erp.dto.formBuilder.SingularValueDto;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface SingularValueMapper {

  SingularValueDto singularValueToSingularValueDto(SingularValue singularValue);

  SingularValue singularValueDtoToSingularValue(SingularValueDto singularValueDto);

  List<SingularValue> singularValueDtoListToSingularValueList(List<SingularValueDto> singularValueDtoList);

  @Named(value = "singularValueDtoToNewSingularValue")
  @Mapping(target = "id", ignore = true)
  SingularValue singularValueDtoToNewSingularValue(SingularValueDto singularValueDto);

  @Named(value = "singularValueDtoListToNewSingularValueList")
  @IterableMapping(qualifiedByName = "singularValueDtoToNewSingularValue")
  List<SingularValue> singularValueDtoListToNewSingularValueList(List<SingularValueDto> singularValueDtoList);
}
