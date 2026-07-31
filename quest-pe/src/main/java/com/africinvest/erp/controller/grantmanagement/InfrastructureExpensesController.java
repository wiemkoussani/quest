package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.InfrastructureExpensesDto;
import com.africinvest.erp.dto.grantmanagement.RegionalDevelopmentGrantDto;
import com.africinvest.erp.service.grantmanagement.IInfrastructureExpensesService;
import com.africinvest.erp.service.grantmanagement.IRegionalDevelopmentGrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/infrastructure-expenses")
public class InfrastructureExpensesController {

  private final IRegionalDevelopmentGrantService regionalDevelopmentGrantService;
  private final IInfrastructureExpensesService infrastructureExpensesService;

  @PostMapping()
  public ResponseEntity<RegionalDevelopmentGrantDto> saveInfrastructureExpensesGrant(@RequestBody RegionalDevelopmentGrantDto dto) {
    regionalDevelopmentGrantService.saveInfrastructureExpensesGrant(dto);
    return new ResponseEntity<>(dto, HttpStatus.CREATED);
  }

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<InfrastructureExpensesDto> getInfrastructureExpensesGrant(@PathVariable Long id) {
    ResponseEntity<InfrastructureExpensesDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      InfrastructureExpensesDto infrastructureExpensesDto = infrastructureExpensesService.getGrant(id);
      return new ResponseEntity<>(infrastructureExpensesDto, HttpStatus.OK);

    }
    return response;
  }

  @PutMapping("/update-grant")
  public ResponseEntity<RegionalDevelopmentGrantDto> updateInfrastructureExpensesGrant(@RequestBody RegionalDevelopmentGrantDto dto) {
    RegionalDevelopmentGrantDto regionalDevelopmentGrantDto = regionalDevelopmentGrantService.updateInfrastructureExpensesGrant(dto);
    return new ResponseEntity<>(regionalDevelopmentGrantDto, HttpStatus.CREATED);
  }

  @GetMapping(value = "/launch/first-bloc/{id:^[0-9]*$}")
  public ResponseEntity<InfrastructureExpensesDto> launchInfrastructureExpensesGrantProcess(@PathVariable Long id) {
    ResponseEntity<InfrastructureExpensesDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      infrastructureExpensesService.launchInfraStructureExpensesProcessFirstBloc(id);
      return new ResponseEntity<>(HttpStatus.OK);
    }
    return response;
  }

  @GetMapping(value = "/launch/second-bloc/{id:^[0-9]*$}")
  public ResponseEntity<InfrastructureExpensesDto> launchInfrastructureExpensesGrantProcessSecondBloc(@PathVariable Long id) {
    ResponseEntity<InfrastructureExpensesDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      infrastructureExpensesService.launchInfraStructureExpensesProcessSecondBloc(id);
      return new ResponseEntity<>(HttpStatus.OK);
    }
    return response;
  }
}
