package com.africinvest.erp.service.outlook;

import com.africinvest.erp.dto.userManagement.AIUserDto;

import jakarta.mail.MessagingException;
import java.util.List;

public interface IOutlookMailService {

  public boolean loginEmailSender(String email, String password, String domain)
      throws MessagingException;

  public List<String> getMailSenders();

  public AIUserDto findAIUserByEmail(String email);
}
