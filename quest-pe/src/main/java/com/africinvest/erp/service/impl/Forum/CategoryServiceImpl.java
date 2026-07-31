package com.africinvest.erp.service.impl.Forum;

import com.africinvest.erp.converters.mappers.CategoryMapper;
import com.africinvest.erp.domain.forum.Category;
import com.africinvest.erp.dto.forum.CategoryDto;
import com.africinvest.erp.repository.forum.CategoryRepository;
import com.africinvest.erp.service.forum.ICategoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements ICategoryService {


  private final CategoryRepository categoryRepository;

  private final CategoryMapper categoryMapper;

  @Override
  public List<CategoryDto> getAllCategories() {
    List<Category> categories = findAll();
    return categoryMapper.categoryListToCategoryDtoList(categories);
  }

  private List<Category> findAll() {
    return categoryRepository.findAll();
  }

  @Override
  public CategoryDto saveCategory(CategoryDto categoryDto) {
    Category savedCategory = categoryRepository.save(
        categoryMapper.categoryDtoToCategory(categoryDto));
    return categoryMapper.categoryToCategoryDto(savedCategory);
  }

  @Override
  public void deleteCategoryById(Long id) {
    this.categoryRepository.deleteById(id);
  }

}











