package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.SustainableDevelopmentDto;
import com.africinvest.erp.service.grantmanagement.ISustainableDevelopmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/sustainable-development")
public class SustainableDevelopmentController {

  private final ISustainableDevelopmentService sustainableDevelopmentService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<SustainableDevelopmentDto> getSustainableDevelopment(@PathVariable Long id) {
    ResponseEntity<SustainableDevelopmentDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      SustainableDevelopmentDto sustainableDevelopmentDto = sustainableDevelopmentService.getSustainableDevelopment(id);
      return new ResponseEntity<>(sustainableDevelopmentDto, HttpStatus.OK);

    }
    return response;
  }
}