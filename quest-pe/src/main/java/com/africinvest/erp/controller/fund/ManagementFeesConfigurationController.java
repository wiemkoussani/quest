package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesWrapperDto;
import com.africinvest.erp.service.Fund.IManagementFeesConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/management-fees/configurations")
public class ManagementFeesConfigurationController {

  private final IManagementFeesConfigurationService managementFeesConfigurationService;


  @PostMapping()
  public ResponseEntity<Void> saveConfigurations(@RequestBody ManagementFeesWrapperDto wrapperDto) {
    managementFeesConfigurationService.saveConfigurations(wrapperDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping(value = "/{fundId}")
  public ResponseEntity<List<ManagementFeesConfigurationDto>> getConfigurations(
      @PathVariable Long fundId) {
    return new ResponseEntity<>(
        managementFeesConfigurationService.getConfigurationsByFund(fundId), HttpStatus.CREATED);
  }
}
