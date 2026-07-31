package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantParameterDto;
import com.africinvest.erp.service.grantmanagement.IGrantParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/parameters/grant")
@RequiredArgsConstructor
public class GrantParametersController {

  private final IGrantParameterService grantParameterService;

  @GetMapping()
  public ResponseEntity<GrantParameterDto> getGrantParameters() {
    return new ResponseEntity<>(
        grantParameterService.getGrantParameters(), HttpStatus.CREATED);

  }
}
