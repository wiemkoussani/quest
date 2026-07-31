package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import com.africinvest.erp.dto.general.StaticSubCategoryDto;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface StaticCategoryMapper {

  @Mapping(target = "subCategories", expression = "java(mapSubCategories(dto))")
  @Mapping(target = "staticCategoryType", ignore = true)
  @Mapping(target = "staticSubCategory", ignore = true)
  StaticCategory staticCategoryDtoToStaticCategory(StaticCategoryDto dto);

  @Mapping(target = "subCategories", expression = "java(mapSubCategoriesDto(entity))")
  StaticCategoryDto staticCategoryToStaticCategoryDto(StaticCategory entity);

  default Set<StaticSubCategoryDto> mapSubCategoriesDto(StaticCategory entity) {
    return entity
        .getSubCategories()
        .stream()
        .map(elem -> new StaticSubCategoryDto(false, elem))
        .collect(Collectors.toSet());
  }

  default Set<String> mapSubCategories(StaticCategoryDto dto) {
    return dto
        .getSubCategories()
        .stream()
        .map(StaticSubCategoryDto::getValue)
        .collect(Collectors.toSet());
  }
}
