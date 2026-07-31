package com.africinvest.erp.controller.formBuilder;

import com.africinvest.erp.dto.formBuilder.CustomTabViewDto;
import com.africinvest.erp.dto.formBuilder.CustomTabViewValuesDto;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/form-builder/custom-tab-views")
public class CustomTabViewController {

  private final FormBuilderService formBuilderService;

  @PostMapping(value = "/{customSectionId}")
  public ResponseEntity<CustomTabViewDto> addNewCustomTabView(@PathVariable Long customSectionId,
                                                              @RequestBody CustomTabViewDto customTabViewDto) {
    CustomTabViewDto customTabViewList = formBuilderService.addNewCustomTabView(customSectionId, customTabViewDto);
    return new ResponseEntity<>(customTabViewList, HttpStatus.CREATED);
  }

  @PostMapping
  public ResponseEntity<CustomTabViewDto> updateCustomTabView(@RequestBody CustomTabViewDto customTabViewDto) {
    CustomTabViewDto customTabViewList = formBuilderService.updateCustomTabView(customTabViewDto);
    return new ResponseEntity<>(customTabViewList, HttpStatus.CREATED);
  }

  @DeleteMapping(value = "/{tabViewId}")
  public ResponseEntity<Void> deleteCustomTabView(@PathVariable Long tabViewId) {
    formBuilderService.deleteTabView(tabViewId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/submitted-form")
  public ResponseEntity<CustomTabViewValuesDto> saveCustomTabViewValues(@RequestBody CustomTabViewValuesDto customTabViewValuesDto) throws ClassNotFoundException {
    CustomTabViewValuesDto savedCustomTabViewValuesDto = formBuilderService.saveCustomTabViewValues(customTabViewValuesDto);
    return new ResponseEntity<>(savedCustomTabViewValuesDto, HttpStatus.CREATED);
  }
}
