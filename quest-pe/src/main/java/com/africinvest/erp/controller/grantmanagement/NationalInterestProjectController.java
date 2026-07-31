package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.NationalInterestProjectDto;
import com.africinvest.erp.service.grantmanagement.INationalInterestProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/national-interest-project")
public class NationalInterestProjectController {

  private final INationalInterestProjectService nationalInterestProjectService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<NationalInterestProjectDto> getNationalInterestProject(@PathVariable Long id) {
    ResponseEntity<NationalInterestProjectDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      NationalInterestProjectDto nationalInterestProjectDto = nationalInterestProjectService.getNationalInterestProject(id);
      return new ResponseEntity<>(nationalInterestProjectDto, HttpStatus.OK);

    }
    return response;
  }
}
