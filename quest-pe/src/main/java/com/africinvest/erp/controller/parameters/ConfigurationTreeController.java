package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;
import com.africinvest.erp.service.Parameter.IConfigurationTreeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/configurations")
public class ConfigurationTreeController {

  private final IConfigurationTreeService configService;


  @GetMapping()
  public ResponseEntity<ConfigurationTreeDto> getConfigurationTree() {
    return new ResponseEntity<>(
        configService.getConfigrationTree(), HttpStatus.OK);
  }

  @PostMapping(value = "/tree")
  @PreAuthorize(value = "hasPermission(#user,'editParameters') || hasPermission(#user,'removeParameters') || hasPermission(#user,'addParameters')")
  public ResponseEntity<ConfigurationTreeDto> postNewConfigurationTree(
      @RequestBody ConfigurationTreeDto tree) {
    ResponseEntity<ConfigurationTreeDto> configurationTreeDto = null;
    if (tree != null) {
      configurationTreeDto = new ResponseEntity<>(
          configService.saveConfigurationTree(tree),
          HttpStatus.CREATED);
    }
    return configurationTreeDto;
  }

  @GetMapping(value = "/updated-after/{date}")
  public ResponseEntity<Boolean> checkForUpdates(@PathVariable Long date) {
    return new ResponseEntity<>(configService.needsAnUpdate(date), HttpStatus.OK);
  }

}
