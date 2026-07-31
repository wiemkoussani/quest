package com.africinvest.erp.service.impl.authentication;

import com.africinvest.app.CustomPasswordValidator;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.domain.userManagement.ResetPasswordRequest;
import com.africinvest.erp.dto.userManagement.AIUserLoginPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserResetPasswordDto;
import com.africinvest.erp.enumerations.MailReceiverType;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UUIDNotFoundException;
import com.africinvest.erp.exception.UnchangedPasswordException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.IPasswordHistoryRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.repository.userManagement.ResetPasswordRequestRepository;
import com.africinvest.erp.service.UserManagement.IPasswordPolicyService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

@Service
@RequiredArgsConstructor
public class ResetPassword {

  public static final int DEFAULT_PASSWORD_LENGTH = 8;
  private final AIUserRepository userRepository;
  private final InvestorPortalUserRepository ipUserRepository;
  private final IMailSender mailSender;
  private final ResetPasswordRequestRepository requestRepository;
  private final IPasswordHistoryRepository passwordHistoryRepository;
  private final CustomPasswordValidator passwordValidator;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final IPasswordPolicyService passwordPolicyService;

  @Value("${application.rootApplicationUrl}")
  private String rootPath;

  private final SessionBean sessionBean;

  public boolean checkEmailExistance(String email) {
    Long count = userRepository.findMailExistance(email);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }


  public void sendResetUrl(String mail) {
    String token = UUID.randomUUID().toString();
    AIUser user = userRepository.findByEmailAndDisabledFalse(mail);
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.ERP_RESET_PASSWORD_URL);
    ResetPasswordRequest request = new ResetPasswordRequest();
    request.setUuid(token);
    request.setUser(user);
    request.setRequestDate(new Date());
    requestRepository.save(request);
    String redirectUrl = sessionBean.getBaseUrl();
    List<SubsidiaryParmeter> parameters = user.getUserSubSidiary();
    if( parameters != null && !parameters.isEmpty()){
      for (SubsidiaryParmeter parameter : parameters) {
        String clientName = parameter.getValue() == null ? null : parameter.getValue().toString();
        if(parameter.getSubsidiaryLink() != null)
        {
            redirectUrl = parameter.getSubsidiaryLink();
        }

          String url = clientName == null ? redirectUrl + "/v2/auth/#/reset-password?id=" + token
            : redirectUrl + "/v2/auth/#/reset-password?id=" + token + "&client=" + clientName;
        Map<String, String> extraParams = new HashMap<>();
        extraParams.put("resetPasswordUrl", url);
        this.sendResetPasswordMail(user, template, extraParams, mail);
      }
    }else{
      String url = redirectUrl + "/v2/auth/#/reset-password?id=" + token;
      Map<String, String> extraParams = new HashMap<>();
      extraParams.put("resetPasswordUrl", url);
      this.sendResetPasswordMail(user, template, extraParams, mail);
    }
  }
  private void sendResetPasswordMail(AIUser user, MailTemplate template, Map<String, String> extraParams,String mail) {
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail email = new Mail();
    email.setMailSubject("Reset Password");
    email.setMailContent(mailBodyWithMergeTags);
    email.setMailTo(mail);
    email.setMailCc(new String[]{});
    mailSender.sendMailFromClass(email, this.getClass().getSimpleName());
  }
  public void sendNewInvestorPassword(String uuid) throws UUIDNotFoundException {
    ResetPasswordRequest request = requestRepository.findByUuid(uuid);
    Date currentDate = new Date();
    if (request != null) {
      if (currentDate.getTime() - request.getRequestDate().getTime() < (TimeConstants.DAY * TimeConstants.FIVE_DAYS)) {
        generateDefaultPasswordForInvestorAccount(request.getIpUser().getEmail());
      }
      requestRepository.delete(request);
    } else {
      throw new UUIDNotFoundException();
    }
  }

  private String generateDefaultPasswordForInvestorAccount(String mailAddress) {
    StringBuilder password = new StringBuilder();
    StringBuilder lower = new StringBuilder();
    StringBuilder upper = new StringBuilder();
    StringBuilder numeric = new StringBuilder("1234567890");
    StringBuilder symbols = new StringBuilder("&#-@=()[]{}!*/+");
    StringBuilder listAphaNum = new StringBuilder();
    for (char i = 'a'; i <= 'z'; i++) {
      lower.append(i);
    }
    for (char i = 'A'; i <= 'Z'; i++) {
      upper.append(i);
    }
    listAphaNum.append(lower.toString() + upper.toString() + numeric.toString() + symbols.toString());
    Random randomGenerator = new Random();
    for (int i = 0; i < DEFAULT_PASSWORD_LENGTH; i++) {
      int index;
      index = randomGenerator.nextInt(listAphaNum.length());
      password.append(listAphaNum.charAt(index));
    }
    InvestorPortalUser user = ipUserRepository.findByEmailAndDisabledFalse(mailAddress);
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    String encodedPwd = encoder.encode(password.toString());
    user.setPassword(encodedPwd);
    ipUserRepository.save(user);
    sendDefaultPassword(mailAddress, password.toString());
    return password.toString();
  }

  private void sendDefaultPassword(String receiverMailAdress, String password) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.NEW_PASSWORD);
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("password", password);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, null, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("New Password");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailTo(receiverMailAdress);
    mail.setMailCc(new String[]{});
    mailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
  }

  public List<String> resetFirstPassword(AIUserLoginPasswordDto loginPasswordDto)
      throws UserNotFoundException, PasswordNotMatchedException, UnchangedPasswordException {
    List<String> errorsCode = new ArrayList<>();
    Errors errors = new BeanPropertyBindingResult(loginPasswordDto.getNewPassword(), "newPassword");
    passwordValidator.validate(new Object[]{loginPasswordDto.getNewPassword(), loginPasswordDto.getLogin()}, errors);

    AIUser user = userRepository.findByLogin(loginPasswordDto.getLogin());
    if (user != null) {
      PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(user.getLogin());
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      if (encoder.matches(loginPasswordDto.getCurrentPassword(), passwordHistory.getPassword())) {
        if (!encoder.matches(loginPasswordDto.getNewPassword(), passwordHistory.getPassword())) {

          if (errors.hasErrors()) {
            errors.getAllErrors().forEach(error -> {
              errorsCode.add(error.getCode());
            });
            return errorsCode;
          }

          PasswordHistory newPassword = this.createNewPasswordHistory(
              encoder.encode(loginPasswordDto.getNewPassword()),
              false,
              PasswordStatusEnum.DEFAULT_PASSWORD_CHANGED,
              user);
          passwordHistory.setActive(false);
          PasswordHistory savedNewPassword = passwordHistoryRepository.save(newPassword);
          user.getPasswords().add(savedNewPassword);
          userRepository.save(user);
        } else {
          throw new UnchangedPasswordException();
        }

      } else {
        throw new PasswordNotMatchedException();
      }
    } else {
      throw new UserNotFoundException();
    }
    return errorsCode;
  }

  public List<String> resetPassword(AIUserResetPasswordDto resetPasswordDto)
      throws UUIDNotFoundException, UnchangedPasswordException, UserNotFoundException {
    List<String> errorsCode = new ArrayList<>();
    ResetPasswordRequest request = requestRepository.findByUuid(resetPasswordDto.getUuid());
    Errors errors = new BeanPropertyBindingResult(resetPasswordDto.getNewPassword(), "newPassword");
    passwordValidator.validate(new Object[]{resetPasswordDto.getNewPassword(), request.getUser().getLogin()}, errors);

    if (errors.hasErrors()) {
      errors.getAllErrors().forEach(error -> {
        errorsCode.add(error.getCode());
      });
      return errorsCode;
    }
    Date currentDate = new Date();
    if (request != null) {
      if (currentDate.getTime() - request.getRequestDate().getTime() < TimeConstants.FIFTEEN_MINUTES_IN_MILLIS) {
        AIUser user = request.getUser();
        if (user != null) {
          PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(user.getLogin());
          System.out.println("user email==>" + user.getEmail());
          System.out.println("userName ==>" + user.getUsername());
          BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
          if (!encoder.matches(resetPasswordDto.getNewPassword(), passwordHistory.getPassword())) {
            PasswordHistory newPassword = this.createNewPasswordHistory(encoder.encode(resetPasswordDto.getNewPassword()), false,
                PasswordStatusEnum.PASSWORD_RESET, user);
            user.getPasswords().add(passwordHistoryRepository.save(newPassword));
            passwordHistory.setActive(false);
            requestRepository.delete(request);
          } else {
            throw new UnchangedPasswordException();
          }
        } else {
          throw new UserNotFoundException();
        }
      } else {
        System.out.println("Sorry, your token expired");
        requestRepository.delete(request);
      }
    } else {
      throw new UUIDNotFoundException();
    }
    return errorsCode;
  }

  private PasswordHistory createNewPasswordHistory(String newPassword, boolean mustChangePassword, PasswordStatusEnum passwordStatusEnum,
      AIUser user) {
    return new PasswordHistory(newPassword, true, passwordStatusEnum, mustChangePassword, new Date(), user);
  }


  public Boolean verifyUserPasswordExpiration(String login) {
    return this.isPasswordExpired(login);
  }

  public boolean isPasswordExpired(String login) {
    PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(login);
    return passwordPolicyService.isPasswordExpired(passwordHistory);
  }
}
