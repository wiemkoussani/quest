package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.domain.userManagement.ResetPasswordRequest;
import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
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
public class InvestorPortalResetPassword {


  private final InvestorPortalUserRepository ipUserRepository;
  private final IMailSender mailSender;
  private final ResetPasswordRequestRepository requestRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final MailTemplateRepository mailTemplateRepository;
  @Value("${application.rootApplicationUrl}")
  private String rootPath;
  @Value("${application.investorPortalRootApplicationUrl}")
  private String IPRootPath;

  private final InvestorPortalSession sessionBean;

  public void sendInvestorResetUrl(String mail) {
    String token = UUID.randomUUID().toString();
    InvestorPortalUser ipUser = ipUserRepository.findByEmailAndDisabledFalse(mail);
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.INVESTOR_PORTAL_RESET_PASSWORD_URL);
    ResetPasswordRequest request = new ResetPasswordRequest();
    request.setUuid(token);
    request.setIpUser(ipUser);
    request.setRequestDate(new Date());
    requestRepository.save(request);
    String url = sessionBean.getInvestorPortalRootApplicationUrl() + "portals/auth-investor/#/reset-password?id=" + token;
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("resetPasswordUrl", url);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, ipUser, extraParams);
    Mail email = new Mail();
    email.setMailSubject("Reset Password");
    email.setMailContent(mailBodyWithMergeTags);
    email.setMailTo(mail);
    email.setMailCc(new String[]{});
    mailSender.sendMailFromClass(email, this.getClass().getSimpleName());

  }

  public Boolean checkIPTokenValidation(String token) {
    ResetPasswordRequest request = requestRepository.findByUuid(token);
    Date currentDate = new Date();
    if (request != null) {
      if (currentDate.getTime() - request.getRequestDate().getTime() < (TimeConstants.FIFTEEN_MINUTES_IN_MILLIS)) {
        System.out.println(
            "********* " + (currentDate.getTime() - request.getRequestDate().getTime()));
        return true;
      }
    }
    return false;
  }

  public void resetFirstIPPassword(AIUserLoginPasswordDto loginPasswordDto)
      throws PasswordNotMatchedException {
    InvestorPortalUser user = ipUserRepository.findByLogin(loginPasswordDto.getLogin());
    if (user != null) {
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      if (encoder.matches(loginPasswordDto.getCurrentPassword(), user.getPassword())) {
        user.setPassword(encoder.encode(loginPasswordDto.getNewPassword()));
        user.setMustChangedPassword(false);
        user.setPasswordStatus(PasswordStatusEnum.DEFAULT_PASSWORD_CHANGED);
        user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_ACTIVATED);
        ipUserRepository.save(user);
      } else {
        throw new PasswordNotMatchedException();
      }
    }
  }

  public void resetIPPassword(AIUserResetPasswordDto resetPasswordDto)
      throws UUIDNotFoundException {

    ResetPasswordRequest request = requestRepository.findByUuid(resetPasswordDto.getUuid());
    if (request != null) {
      InvestorPortalUser user = request.getIpUser();
      if (user != null) {
        System.out.println("user email==>" + user.getEmail());
        System.out.println("userName ==>" + user.getUsername());
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(resetPasswordDto.getNewPassword()));
        user.setMustChangedPassword(false);
        ipUserRepository.save(user);
        requestRepository.delete(request);
      }
    } else {
      throw new UUIDNotFoundException();
    }

  }

  public boolean checkInvestorEmailExistance(String email) {
    Long count = ipUserRepository.findMailExistance(email);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }
}
