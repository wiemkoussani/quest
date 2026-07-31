package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.PasswordPolicySettingsDto;
import com.africinvest.erp.service.UserManagement.IPasswordPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/password-policy/settings")
public class PasswordPolicyController {

  private final IPasswordPolicyService passwordPolicyService;

  @PostMapping()
  public ResponseEntity<PasswordPolicySettingsDto> saveSettings(@RequestBody PasswordPolicySettingsDto passwordPolicySettingsDto) {
    ResponseEntity<PasswordPolicySettingsDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (passwordPolicySettingsDto != null) {
      PasswordPolicySettingsDto savedPasswordPolicySettings = passwordPolicyService.savePasswordPolicySettings(passwordPolicySettingsDto);
      if (savedPasswordPolicySettings != null) {
        responseEntity = new ResponseEntity<>(savedPasswordPolicySettings, HttpStatus.CREATED);
      }
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<PasswordPolicySettingsDto> getMostRecentSettings() {
    ResponseEntity<PasswordPolicySettingsDto> responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    PasswordPolicySettingsDto mostRecentPasswordPolicySettings = passwordPolicyService.getPasswordPolicySettings();
    if (mostRecentPasswordPolicySettings != null) {
      responseEntity = new ResponseEntity<>(mostRecentPasswordPolicySettings, HttpStatus.OK);
    }
    return responseEntity;
  }
}
