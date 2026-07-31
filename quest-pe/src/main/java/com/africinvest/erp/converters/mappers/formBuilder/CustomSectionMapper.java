package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.dto.formBuilder.CustomSectionDetailsDto;
import com.africinvest.erp.dto.formBuilder.CustomSectionDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomTabViewMapper.class})
public interface CustomSectionMapper {
  CustomSection customSectionDtoToCustomSection(CustomSectionDto customSectionDto);

  CustomSectionDto customSectionToCustomSectionDto(CustomSection customSection);

  List<CustomSection> customSectionDtoListToCustomSectionList(List<CustomSectionDto> customSectionDtos);

  List<CustomSectionDto> customSectionListToCustomSectionDtoList(List<CustomSection> customSection);

  CustomSection customSectionDetailsDtoToCustomSection(CustomSectionDetailsDto customSectionDetailsDto);

  CustomSectionDetailsDto customSectionToCustomSectionDetailsDto(CustomSection customSection);

  List<CustomSection> customSectionDetailsDtoListToCustomSectionList(List<CustomSectionDetailsDto> customSectionDetailsDtos);

  List<CustomSectionDetailsDto> customSectionListToCustomSectionDetailsDtoList(List<CustomSection> customSection);

}
