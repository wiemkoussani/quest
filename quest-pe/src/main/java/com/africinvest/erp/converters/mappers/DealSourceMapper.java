package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.dto.deal.DealSourceDto;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {ParameterMapper.class, AfricinvestEntityMapper.class}
)
public interface DealSourceMapper {

  DealSource dealSourceDtoToDealSource(DealSourceDto dto);

  @Named("copyDealSource")
  @Mapping(target = "id", ignore = true)
  DealSource copyDealSource(DealSource dealSource);

  Set<DealSource> dealSourceDtosToDealSources(Set<DealSourceDto> dtos);

  DealSourceDto dealSourceToDealSourceDto(DealSource dealSource);

  Set<DealSourceDto> dealSourcesToDealSourceDtos(Set<DealSource> dealSources);
}
