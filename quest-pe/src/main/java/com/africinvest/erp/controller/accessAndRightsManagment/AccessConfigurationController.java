package com.africinvest.erp.controller.accessAndRightsManagment;

import com.africinvest.erp.dto.configuration.BehavioralConfigurationDto;
import com.africinvest.erp.dto.configuration.IPAddressRestrictionConfigurationDto;
import com.africinvest.erp.service.accessAndRightsManagment.IAccessConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/access-configurations")
@RequiredArgsConstructor
public class AccessConfigurationController {

  private final IAccessConfigurationService accessConfigurationService;


  @PostMapping(value = "/ip-address-restriction")
  public ResponseEntity<Void> saveIPAddressRestrictionConfiguration(
      @RequestBody IPAddressRestrictionConfigurationDto config) {
    accessConfigurationService.saveIPAddressRestrictionConfiguration(config);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/ip-address-restriction")
  public ResponseEntity<IPAddressRestrictionConfigurationDto> getIPAddressRestrictionConfiguration() {
    return new ResponseEntity<>(
        accessConfigurationService.getIPAddressRestrictionConfiguration(), HttpStatus.OK);


  }

  @PostMapping(value = "/behavioral")
  public ResponseEntity<Void> saveBehavioralConfiguration(
      @RequestBody BehavioralConfigurationDto config) {
    accessConfigurationService.saveBehavioralConfiguration(config);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/behavioral")
  public ResponseEntity<BehavioralConfigurationDto> getBehavioralConfiguration() {
    return new ResponseEntity<>(
        accessConfigurationService.getBehavioralConfiguration(), HttpStatus.OK);

  }

}