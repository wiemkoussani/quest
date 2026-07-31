package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.dto.userManagement.PasswordPolicySettingsDto;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.exception.UnchangedPasswordException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.UserManagement.IPasswordPolicyService;
import com.africinvest.erp.service.impl.authentication.ResetPassword;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/reset-password")
public class ResetPasswordController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ResetPassword resetPassword;
  private final IPasswordPolicyService passwordPolicyService;


  @PostMapping()
  public ResponseEntity<List<String>> resetPassword(@RequestBody AIUserResetPasswordDto loginPasswordDto)
      throws UUIDNotFoundException, UserNotFoundException, UnchangedPasswordException {
    return new ResponseEntity<>(resetPassword.resetPassword(loginPasswordDto), HttpStatus.OK);

  }

  @PostMapping(value = "/check/mail-existence")
  public ResponseEntity<Map<String, Boolean>> checkEmailExistance(@RequestBody String email) {
    ResponseEntity<Map<String, Boolean>> responseEntity;
    boolean emailExistence = resetPassword.checkEmailExistance(email);
    Map<String, Boolean> existence = new HashMap<>();
    existence.put("response", emailExistence);
    responseEntity = new ResponseEntity<>(existence, HttpStatus.OK);
    return responseEntity;
  }

  @Deprecated
  @GetMapping(value = "/investor/generate")
  public ResponseEntity<String> generateAndSendNewInvestorPassword(@RequestParam String id) {
    try {
      resetPassword.sendNewInvestorPassword(id);
      return new ResponseEntity<>(
          "A new password has been sent to your mail. Please Check your Inbox !",
          HttpStatus.OK);
    } catch (UUIDNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/send-url")
  public void sendResetPasswordUrl(@RequestBody String email) {
    resetPassword.sendResetUrl(email);
  }

  @PostMapping(value = "/first")
  public ResponseEntity<List<String>> resetFirstPassword(
      @RequestBody AIUserLoginPasswordDto loginPasswordDto) {
    try {

      return new ResponseEntity<>(resetPassword.resetFirstPassword(loginPasswordDto), HttpStatus.OK);
    } catch (UserNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (PasswordNotMatchedException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (UnchangedPasswordException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    }

  }

  @GetMapping(value = "/password-policy/settings")
  public PasswordPolicySettingsDto getPasswordPolicySettings() {
    return this.passwordPolicyService.getPasswordPolicySettings();
  }


  @GetMapping(value = "/check/password-expiration/{login}")
  public ResponseEntity<Boolean> verifyUserPasswordExpiration(@PathVariable String login) {
    return new ResponseEntity<>(this.resetPassword.verifyUserPasswordExpiration(login), HttpStatus.OK);
  }

}
