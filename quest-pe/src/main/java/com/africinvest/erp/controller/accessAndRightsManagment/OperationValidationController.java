package com.africinvest.erp.controller.accessAndRightsManagment;

import com.africinvest.erp.dto.configuration.EntityConfigurationDto;
import com.africinvest.erp.service.accessAndRightsManagment.IOperationValidationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/operation-validation")
@RequiredArgsConstructor
public class OperationValidationController {

  private final IOperationValidationService operationValidationService;


  @PostMapping(value = "/configurations")
  public ResponseEntity<Void> saveDeleteConfiguration(
      @RequestBody List<EntityConfigurationDto> configs) {
    operationValidationService.saveDeleteConfiguration(configs);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/configurations")
  public ResponseEntity<List<EntityConfigurationDto>> getDeleteConfigurations() {
    return new ResponseEntity<>(
        operationValidationService.getDeleteConfigurations(), HttpStatus.OK);
  }

}
