package com.africinvest.erp.controller.versioning;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/version")
public class VersionController {

  @Value("${build.version}")
  private String version;

  @GetMapping("/number")
  public ResponseEntity<Map<String, String>> getVersion() {
    Map<String, String> map = new HashMap<>();
    map.put("version", version);
    return new ResponseEntity<>(map, HttpStatus.OK);
  }
}
