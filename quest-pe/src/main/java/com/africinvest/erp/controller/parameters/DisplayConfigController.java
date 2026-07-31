package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.parameter.DisplayConfigDto;
import com.africinvest.erp.service.Parameter.IDisplayConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/display-config")
public class DisplayConfigController {

  private final IDisplayConfigService displayConfigService;


  @GetMapping
  public ResponseEntity<DisplayConfigDto> getDisplayConfig() {
    return new ResponseEntity<>(this.displayConfigService.getDisplayConfig(), HttpStatus.OK);
  }

  @PostMapping
  public ResponseEntity<DisplayConfigDto> addDisplayConfig(
      @RequestBody DisplayConfigDto displayConfigDto) {
    return new ResponseEntity<>(this.displayConfigService.saveDisplayConfig(displayConfigDto),
        HttpStatus.OK);
  }

  @PutMapping
  public ResponseEntity<DisplayConfigDto> updateDisplayConfig(
      @RequestBody DisplayConfigDto displayConfigDto) {
    return new ResponseEntity<>(this.displayConfigService.updateDisplayConfig(displayConfigDto),
        HttpStatus.OK);
  }
}
