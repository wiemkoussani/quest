package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomTabView;
import com.africinvest.erp.dto.formBuilder.CustomTabViewDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface CustomTabViewMapper {
  CustomTabView customTabViewDtoToCustomTabView(CustomTabViewDto customTabViewDto);

  CustomTabViewDto customTabViewToCustomTabViewDto(CustomTabView customTabView);

  List<CustomTabView> customTabViewDtoListToCustomTabViewList(List<CustomTabViewDto> customTabViewDtos);

  List<CustomTabViewDto> customTabViewListToCustomTabViewDtoList(List<CustomTabView> customTabViews);

  void customTabViewDtoToCustomTabView(@MappingTarget CustomTabView customTabView, CustomTabViewDto customTabViewDto);
}
