package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.ResetPasswordRequest;
import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.repository.userManagement.ResetPasswordRequestRepository;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyPortalResetPassword {

  private final CompanyPortalUserRepository cpUserRepository;
  private final ResetPasswordRequestRepository requestRepository;
  private final IMailSender mailSender;
  private final IMailingMergeTagsService mergeTagsService;
  private final MailTemplateRepository mailTemplateRepository;
  @Value("${application.companyPortalRootApplicationUrl}")
  private String cpRootPath;

  private final CompanyPortalSession sessionBean;

  public void resetFirstCPPassword(AIUserLoginPasswordDto loginPasswordDto) {
    CompanyPortalUser user = cpUserRepository.findByLogin(loginPasswordDto.getLogin());
    if (user != null) {
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      if (encoder.matches(loginPasswordDto.getCurrentPassword(), user.getPassword())) {
        user.setPassword(encoder.encode(loginPasswordDto.getNewPassword()));
        user.setMustChangedPassword(false);
        cpUserRepository.save(user);
      }
    }
  }


  public boolean checkCompanyEmailExistance(String email) {
    Long count = cpUserRepository.checkMailExistance(email);
    return count != 0;
  }

  public void sendCompanyResetUrl(String mail) {
    String token = UUID.randomUUID().toString();
    CompanyPortalUser cpUser = cpUserRepository.findByEmailAndDisabledFalse(mail);
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.COMPANY_PORTAL_RESET_PASSWORD_URL);
    ResetPasswordRequest request = new ResetPasswordRequest();
    request.setUuid(token);
    request.setCpUser(cpUser);
    request.setRequestDate(new Date());
    requestRepository.save(request);
    String cpRoot = sessionBean.buildUrl("company-portal/auth-company/#/reset-password?id=");
    String url = cpRoot + token;
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("resetPasswordUrl", url);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, cpUser, extraParams);
    Mail email = new Mail();
    email.setMailSubject("Reset Password");
    email.setMailContent(mailBodyWithMergeTags);
    email.setMailTo(mail);
    email.setMailCc(new String[]{});
    mailSender.sendMailFromClass(email, this.getClass().getSimpleName());

  }

  public Boolean checkCPTokenValidation(String token) {
    ResetPasswordRequest request = requestRepository.findByUuid(token);
    Date currentDate = new Date();
    if (request != null && currentDate.getTime() - request.getRequestDate().getTime() < (TimeConstants.FIFTEEN_MINUTES_IN_MILLIS)) {
      System.out.println(
          "********* " + (currentDate.getTime() - request.getRequestDate().getTime()));
      return true;
    }

    return false;
  }

  public void resetCPPassword(AIUserResetPasswordDto resetPasswordDto)
      throws UUIDNotFoundException {

    ResetPasswordRequest request = requestRepository.findByUuid(resetPasswordDto.getUuid());
    if (request != null) {
      CompanyPortalUser user = request.getCpUser();
      if (user != null) {
        System.out.println("user email==>" + user.getEmail());
        System.out.println("userName ==>" + user.getUsername());
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(resetPasswordDto.getNewPassword()));
        user.setMustChangedPassword(false);
        cpUserRepository.save(user);
        requestRepository.delete(request);
      }
    } else {
      throw new UUIDNotFoundException();
    }

  }
}
