package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantTaskDetailsDto;
import com.africinvest.erp.service.grantmanagement.IGrantTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/tasks")
public class GrantTaskController {

  private final IGrantTaskService grantTaskService;

  @GetMapping("/{id}")
  public GrantTaskDetailsDto getGrantTaskDetails(@PathVariable Long id) {
    return grantTaskService.getGrantTaskDetails(id);
  }
}
