package com.africinvest.erp.controller.commons;

import com.africinvest.erp.service.Crm.IContactInfoService;
import com.africinvest.erp.service.impl.authentication.CompanyPortalResetPassword;
import com.africinvest.erp.service.impl.authentication.InvestorPortalResetPassword;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp")
public class EmailValidationController {

  private final CompanyPortalResetPassword cpResetPassword;
  private final InvestorPortalResetPassword ipResetPassword;
  private final IContactInfoService contactInfoService;
  private String alreadyExists = "alreadyExists";


  @PostMapping(value = "/inv-portal/validate-mail")
  Map<String, Boolean> testIPMailValidation(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<>();
    map.put(alreadyExists, ipResetPassword.checkInvestorEmailExistance(email));
    return map;
  }


  @PostMapping(value = "/company-portal/validate-mail")
  Map<String, Boolean> testCPMailValidation(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<>();
    map.put(alreadyExists, cpResetPassword.checkCompanyEmailExistance(email));
    return map;
  }


  @PostMapping(value = "/contacts/validate-mail")
  Map<String, Boolean> testMailValidation(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<>();
    map.put(alreadyExists, contactInfoService.mailAlreadyExists(email));
    return map;
  }
}
