package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.dto.crm.MailConfigurationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Crm.IMailConfigurationService;
import com.africinvest.erp.service.outlook.IOutlookMailService;
import java.util.List;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook/mails")
public class OutlookMailController {

  private final IMailConfigurationService mailConfigurationService;
  private final IOutlookMailService outlookMailService;

  @PostMapping(value = "/login-sender")
  public boolean loginEmailSender(@RequestParam String email, @RequestParam String password,
      @RequestParam String domain) throws MessagingException {
    return outlookMailService.loginEmailSender(email, password, domain);
  }

  @GetMapping(value = "/it-system-sender")
  public ResponseEntity<List<String>> getMailSender() {
    return new ResponseEntity<>(outlookMailService.getMailSenders(), HttpStatus.OK);
  }

  @PostMapping(value = "/sender")
  public ResponseEntity<AIUserDto> getUserSender(@RequestBody String email) {
    return new ResponseEntity<>(outlookMailService.findAIUserByEmail(email), HttpStatus.OK);
  }

  @GetMapping(value = "/configurations")
  public ResponseEntity<List<MailConfigurationDto>> getAllDomains() {
    return new ResponseEntity<>(mailConfigurationService.findAll(),
        HttpStatus.OK);
  }
}
