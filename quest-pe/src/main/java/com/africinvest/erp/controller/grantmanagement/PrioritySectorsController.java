package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.PrioritySectorsDto;
import com.africinvest.erp.service.grantmanagement.IPrioritySectorsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/priority-sectors")
public class PrioritySectorsController {

  private final IPrioritySectorsService prioritySectorsService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<PrioritySectorsDto> getPrioritySectors(@PathVariable Long id) {
    ResponseEntity<PrioritySectorsDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      PrioritySectorsDto prioritySectorsDto = prioritySectorsService.getPrioritySectors(id);
      return new ResponseEntity<>(prioritySectorsDto, HttpStatus.OK);

    }
    return response;
  }
}

