package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.service.impl.authentication.InvestorPortalResetPassword;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/reset-password/inv-portal")
public class InvestorPortalResetPasswordController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final InvestorPortalResetPassword ipResetPassword;

  @PostMapping(value = "/send-url")
  public void sendResetIPPasswordUrl(@RequestBody String email) {
    ipResetPassword.sendInvestorResetUrl(email);
  }

  @PostMapping(value = "/check/token-validation")
  public Boolean checkIPTokenValidation(@RequestBody String token) {
    return ipResetPassword.checkIPTokenValidation(token);
  }

  @PostMapping(value = "/first")
  public ResponseEntity<String> resetFirstIPPassword(
      @RequestBody AIUserLoginPasswordDto loginPasswordDto) throws PasswordNotMatchedException {
    try {
      ipResetPassword.resetFirstIPPassword(loginPasswordDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (PasswordNotMatchedException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

  }

  @PostMapping()
  public ResponseEntity<String> resetIPPassword(
      @RequestBody AIUserResetPasswordDto loginPasswordDto)
      throws UUIDNotFoundException {
    ipResetPassword.resetIPPassword(loginPasswordDto);
    return new ResponseEntity<>(HttpStatus.OK);

  }

  @PostMapping(value = "/check/mail-existence")
  public ResponseEntity<Map<String, Boolean>> checkInvestorEmailExistance(
      @RequestBody String email) {
    ResponseEntity<Map<String, Boolean>> responseEntity = null;
    boolean emailExistance = ipResetPassword.checkInvestorEmailExistance(email);
    Map<String, Boolean> exitance = new HashMap<>();
    exitance.put("response", emailExistance);
    responseEntity = new ResponseEntity<>(exitance, HttpStatus.OK);
    return responseEntity;
  }

}
