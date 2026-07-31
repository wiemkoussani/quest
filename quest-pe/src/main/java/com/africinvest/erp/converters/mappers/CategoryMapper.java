package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.forum.Category;
import com.africinvest.erp.dto.forum.CategoryDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {PostMapper.class})

public interface CategoryMapper {


  CategoryDto categoryToCategoryDto(Category category);


  Category categoryDtoToCategory(CategoryDto categoryDto);


  List<CategoryDto> categoryListToCategoryDtoList(List<Category> categories);


  List<Category> categoryDtoListToCategoryList(List<CategoryDto> dtos);


}
