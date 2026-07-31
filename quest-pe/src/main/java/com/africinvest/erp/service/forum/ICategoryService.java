package com.africinvest.erp.service.forum;

import com.africinvest.erp.dto.forum.CategoryDto;

import java.util.List;


public interface ICategoryService {

  List<CategoryDto> getAllCategories();

  CategoryDto saveCategory(CategoryDto categoryDto);

  void deleteCategoryById(Long id);

}
