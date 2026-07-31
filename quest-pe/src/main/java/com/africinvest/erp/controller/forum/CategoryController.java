package com.africinvest.erp.controller.forum;

import com.africinvest.erp.dto.forum.CategoryDto;
import com.africinvest.erp.service.forum.ICategoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/forum/categories")
public class CategoryController {

  private final ICategoryService categoryService;


  @PostMapping()
  public ResponseEntity<CategoryDto> addCategory(@RequestBody CategoryDto categoryDto) {
    ResponseEntity<CategoryDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (categoryDto != null) {
      responseEntity = new ResponseEntity<>(categoryService.saveCategory(categoryDto), HttpStatus.OK);

    }
    return responseEntity;
  }

  @GetMapping()
  public List<CategoryDto> getAllCategories() {
    return categoryService.getAllCategories();

  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> removeCategory(@PathVariable Long id) {
    categoryService.deleteCategoryById(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}