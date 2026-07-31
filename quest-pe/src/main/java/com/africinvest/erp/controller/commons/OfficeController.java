package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.service.Parameter.IOfficeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/offices")

public class OfficeController {

  private final IOfficeService officeService;


  @GetMapping()
  public ResponseEntity<List<OfficeDto>> getAllOffices() {
    return new ResponseEntity<>(officeService.getAllOffices(), HttpStatus.OK);
  }


}
