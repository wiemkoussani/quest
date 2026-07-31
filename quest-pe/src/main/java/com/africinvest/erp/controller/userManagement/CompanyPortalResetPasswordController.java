package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.service.impl.authentication.CompanyPortalResetPassword;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/reset-password/company-portal")
public class CompanyPortalResetPasswordController {

  private final CompanyPortalResetPassword cpResetPassword;


  @PostMapping(value = "/first")
  public ResponseEntity resetFirstCPPassword(@RequestBody AIUserLoginPasswordDto loginPasswordDto) {
    cpResetPassword.resetFirstCPPassword(loginPasswordDto);
    return new ResponseEntity(HttpStatus.OK);

  }

  @PostMapping(value = "/check/mail-existence")
  public ResponseEntity<Map<String, Boolean>> checkInvestorEmailExistance(
      @RequestBody String email) {
    ResponseEntity<Map<String, Boolean>> responseEntity = null;
    boolean emailExistance = cpResetPassword.checkCompanyEmailExistance(email);
    Map<String, Boolean> exitance = new HashMap<>();
    exitance.put("response", emailExistance);
    responseEntity = new ResponseEntity<>(exitance, HttpStatus.OK);
    return responseEntity;
  }

  @PostMapping(value = "/send-url")
  public void sendResetCPPasswordUrl(@RequestBody String email) {
    cpResetPassword.sendCompanyResetUrl(email);
  }

  @PostMapping(value = "/check/token-validation")
  public Boolean checkIPTokenValidation(@RequestBody String token) {
    return cpResetPassword.checkCPTokenValidation(token);
  }

  @PostMapping()
  public ResponseEntity<String> resetCPPassword(
      @RequestBody AIUserResetPasswordDto loginPasswordDto)
      throws UUIDNotFoundException {
    cpResetPassword.resetCPPassword(loginPasswordDto);
    return new ResponseEntity<>(HttpStatus.OK);

  }
}
