package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.RegionalDevelopmentGrantDto;
import com.africinvest.erp.service.grantmanagement.IRegionalDevelopmentGrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/regional-development-grant")
public class RegionalDevelopmentGrantController {
  
  private final IRegionalDevelopmentGrantService regionalDevelopmentGrantService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<RegionalDevelopmentGrantDto> getRegionalDevelopmentGrant(@PathVariable Long id) {
    ResponseEntity<RegionalDevelopmentGrantDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      RegionalDevelopmentGrantDto regionalDevelopmentGrantDto = regionalDevelopmentGrantService.getGrantById(id);
      return new ResponseEntity<>(regionalDevelopmentGrantDto, HttpStatus.OK);
    }
    return response;
  }

  @GetMapping(value = "/check-expenses/{id:^[0-9]*$}")
  public ResponseEntity<Boolean> checkForExistingInfrastructureExpenses(@PathVariable Long id) {
    ResponseEntity<Boolean> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      boolean haseInfrastructureExpensesGrant = regionalDevelopmentGrantService.checkForExistingInfrastructureExpensesByGrantId(id);
      return new ResponseEntity<>(haseInfrastructureExpensesGrant, HttpStatus.OK);
    }
    return response;
  }

  @PostMapping(value = "/updateInfrastructureRight/{id:^[0-9]*$}")
  public ResponseEntity<Boolean> updateRegionalDevelopmentGrantInfrastructureRight(@PathVariable Long id,
      @RequestBody RegionalDevelopmentGrantDto dto) {
    return new ResponseEntity<>(regionalDevelopmentGrantService.updateRegionalDevelopmentGrantInfrastructureRight(id, dto), HttpStatus.OK);
  }
}