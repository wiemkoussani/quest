package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.grantmanagement.ProjectParameterDto;
import com.africinvest.erp.service.grantmanagement.IProjectParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/parameters/project")
@RequiredArgsConstructor
public class ProjectParametersController {

  private final IProjectParameterService projectParameterService;

  @GetMapping()
  public ResponseEntity<ProjectParameterDto> getProjectParameters() {
    return new ResponseEntity<>(
        projectParameterService.getProjectParameters(), HttpStatus.CREATED);

  }
}
