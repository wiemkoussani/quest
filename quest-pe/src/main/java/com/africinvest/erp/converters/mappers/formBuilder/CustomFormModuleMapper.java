package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.dto.formBuilder.CustomFormModuleDetailsDto;
import com.africinvest.erp.dto.formBuilder.CustomFormModuleDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomSectionMapper.class, CustomTabViewMapper.class})
public interface CustomFormModuleMapper {
  CustomFormModuleDto customFormModuleToCustomFormModuleDto(CustomFormModule customFormModule);

  CustomFormModule customFormModuleDtoToCustomFormModule(CustomFormModuleDto customFormModuleDto);

  List<CustomFormModuleDto> customFormModuleListToCustomFormModuleDtoList(List<CustomFormModule> customFormModules);

  List<CustomFormModule> customFormModuleDtoListToCustomFormModuleList(List<CustomFormModuleDto> customFormModuleDtos);

  CustomFormModuleDetailsDto customFormModuleToCustomFormModuleDetailsDto(CustomFormModule customFormModule);

  CustomFormModule customFormModuleDetailsDtoToCustomFormModule(CustomFormModuleDetailsDto customFormModuleDetailsDto);

  List<CustomFormModuleDetailsDto> customFormModuleListToCustomFormModuleDetailsDtoList(List<CustomFormModule> customFormModules);

  List<CustomFormModule> customFormModuleDetailsDtoListToCustomFormModuleList(List<CustomFormModuleDetailsDto> customFormModuleDetailsDtos);

}
