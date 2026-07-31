package com.africinvest.erp.controller.formBuilder;

import com.africinvest.erp.dto.formBuilder.CustomSectionDto;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/form-builder/custom-sections")
public class CustomSectionController {

  private final FormBuilderService formBuilderService;

  @PostMapping(value = "/{customFormModuleId}")
  public ResponseEntity<CustomSectionDto> addNewCustomSection(@PathVariable Long customFormModuleId,
      @RequestBody CustomSectionDto customSectionDto) {
    CustomSectionDto customTabViewList = formBuilderService.updateCustomSection(customFormModuleId, customSectionDto);
    return new ResponseEntity<>(customTabViewList, HttpStatus.CREATED);
  }

  @DeleteMapping(value = "/{customSectionId}")
  public ResponseEntity<Void> deleteCustomSection(@PathVariable Long customSectionId) {
    formBuilderService.deleteCustomSection(customSectionId);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
