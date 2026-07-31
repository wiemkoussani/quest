package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.app.CustomPasswordValidator;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.domain.userManagement.UserSession;
import com.africinvest.erp.dto.userManagement.AIUserListViewDto;
import com.africinvest.erp.dto.userManagement.AIUserPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UnchangedPasswordException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.*;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import com.africinvest.erp.service.impl.authentication.JwtService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import com.africinvest.utils.constants.PrefixConstants;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.security.Principal;
import java.util.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

@Service
@RequiredArgsConstructor
public class UserSecurityServiceImpl implements IUserSecurityService {


  private final AIUserRepository aiuserRepository;
  private final IMailSender mailSender;
  private final IEmailService emailService;
  private final AIUserMapper aiUserMapper;
  private final IMailObjectAssociatorService mailObjectAssociator;
  private final IPasswordHistoryRepository passwordHistoryRepository;
  private final CustomPasswordValidator passwordValidator;
  private final IPasswordPolicySettingsRepository passwordPolicySettingsRepository;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final JwtService jwtService;
  private final IUserSessionRepository userSessionRepository;
  private final IInvestorPortalAccessTokenRepository investorPortalAccessTokenRepository;
  private final AccountAccessTokenRepository accountAccessTokenRepository;


  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;
  private final SessionBean sessionBean;
  @Value("${application.client}")
  private String client;
  private String secret = "Quest//ADS";
  public static final int DEFAULT_PASSWORD_LENGTH = 8;


  @Override
  public Boolean validatePassword(HttpServletRequest request, HttpServletResponse response, String password, Principal principal) {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    if (user != null) {
      PasswordHistory currentUserPassword = passwordHistoryRepository.findByActiveTrueAndUser_Login(principal.getName());
      boolean passwordMatch = checkPasswordMatch(password, currentUserPassword.getPassword());
      if (passwordMatch) {
        updateLockScreenClaimToken(request, response, false);
      }
      return passwordMatch;
    }
    return null;
  }

  @Override
  public void lockScreen(HttpServletRequest request, HttpServletResponse response) {
    updateLockScreenClaimToken(request, response, true);
  }

  private void updateLockScreenClaimToken(HttpServletRequest request, HttpServletResponse response, boolean lockScreenState) {
    String token = jwtService.extractTokenFromRequest(request);
    String username = jwtService.extractUsername(token);
    UserSession userSession = userSessionRepository.findByToken(token);
    AIUser user = aiuserRepository.findByLogin(username);
    if (Boolean.TRUE.equals(user.isLockScreenEnabled())) {
      Date expirationDate = jwtService.extractExpiration(token);
      Date issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt);

      Map<String, Object> claims = new HashMap<>();
      claims.put("screenLocked", lockScreenState);

      token = Jwts.builder()
          .setClaims(claims)
          .setSubject(username)
          .setIssuedAt(issuedAt)
          .setExpiration(expirationDate)
          .signWith(SignatureAlgorithm.HS256, secret)
          .compact();

      if (userSession != null) {
        userSession.setToken(token);
      }

      Cookie cookie = new Cookie("Authorization", PrefixConstants.BEARER_TOKEN_PREFIX + token);
      response.addHeader("token", PrefixConstants.BEARER_TOKEN_PREFIX + token);
      cookie.setPath("/quest-pe");
      cookie.setHttpOnly(true);
      if ("true".equals(request.getParameter("rememberme"))) {
        cookie.setMaxAge(TimeConstants.SECONDS_IN_YEAR);
      }
      response.addCookie(cookie);
    }
  }

  private PasswordHistory createNewPassword(String newPasswordValue, PasswordStatusEnum passwordStatusEnum, boolean mustChangePassword,
      AIUser user) {
    return new PasswordHistory(
        newPasswordValue,
        true,
        passwordStatusEnum,
        mustChangePassword,
        new Date(),
        user);
  }

  @Override
  public void updatePasswordHistory(AIUser savedUser, String generatedPassword, boolean mustChangePassword) {
    if (!generatedPassword.equals("")) {
      String encodedPwd = this.encodePassword(generatedPassword);
      PasswordHistory passwordHistory = this.createNewPassword(encodedPwd, PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED,
          mustChangePassword, savedUser);
      savedUser.getPasswords().add(passwordHistoryRepository.save(passwordHistory));
    }
  }

  private String encodePassword(String password) {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    return encoder.encode(password);
  }

  private boolean checkPasswordMatch(String firstPassword, String secondPassword) {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    return encoder.matches(firstPassword, secondPassword);
  }

  @Override
  public boolean isPasswordChangeRequiredOnFirstUse() {
    PasswordPolicySettings passwordPolicySettings = passwordPolicySettingsRepository.findAll().get(0);
    return passwordPolicySettings.isPasswordChangeOnFirstUse();
  }

  @Transactional
  @Override
  public AIUserProfileViewDto sendNewCredentials(AIUserProfileViewDto profile) {
    AIUser user = aiuserRepository.findByLogin(profile.getLogin());
    if (profile.getEmail() != null) {
      String password = generateDefaultPasswordForUserAccount();
      emailService.sendNow("Add User", () -> sendAIUserDefaultPassword(user, password, sessionBean.getBaseUrl()));
      this.deactivateOldPassword(user.getLogin());
      this.updatePasswordHistory(user, password, this.isPasswordChangeRequiredOnFirstUse());
    }
    AIUser savedUser = aiuserRepository.save(user);
    return aiUserMapper.aiUserToAIUserProfileViewDto(savedUser);
  }

  private void deactivateOldPassword(String login) {
    PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(login);
    passwordHistory.setActive(false);
  }

  /**
   * Send an email that contains the generated password
   */
  private void sendAIUserDefaultPassword(AIUser user, String password, String baseUrl) {
    MailTask mailtask;
    AfricinvestEntitySummary aiEntitySummary;
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.DEFAULT_USER_PASSWORD);
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("password", password);
    extraParams.put("applicationBaseUrl", baseUrl);
    extraParams.put("client", client);
    List<SubsidiaryParmeter> parameters = user.getUserSubSidiary();

    if (parameters != null && !parameters.isEmpty()) {
      for (SubsidiaryParmeter parameter : parameters) {

        String clientName = parameter.getValue() == null ? null : parameter.getValue().toString();
        if (clientName != null) {
          extraParams.put("clientName", "?client=" + clientName);
        }
        String clientBaseUrl = parameter.getSubsidiaryLink() == null ? null : parameter.getSubsidiaryLink().toString();
        if (clientBaseUrl != null) {
              extraParams.put("applicationBaseUrl", clientBaseUrl);
          }
        sendDefaultPasswordMail(user, template, extraParams);
      }
    } else {
      sendDefaultPasswordMail(user, template, extraParams);
    }
  }
  private void sendDefaultPasswordMail(AIUser user, MailTemplate template, Map<String, String> extraParams) {
    MailTask mailtask;
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Default Password");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailTo(user.getEmail());
    mail.setMailCc(new String[]{});
    mailtask = mailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
    mailObjectAssociator.associateMailObjectToMailReceiver(mailtask, user.getId(), MailReceiverType.AI_USER.getValue());
  }

  @Override
  public void handleTemporaryAccess(AIUserProfileViewDto profile, AIUser user) {
    if (profile.getTemporaryAccess()) {
      user.setTemporaryAccess(true);
      user.setTemporaryAccessStartDate(profile.getTemporaryAccessStartDate());
      user.setTemporaryAccessEndDate(profile.getTemporaryAccessEndDate());
    }
  }

  @Override
  public String setEmailAndSendPassword(AIUserProfileViewDto profile, AIUser user) {
    if (profile.getEmail() != null) {
      user.setEmail(profile.getEmail());
      String password = generateDefaultPasswordForUserAccount();
      emailService.sendNow("Add User", () -> sendAIUserDefaultPassword(user, password, sessionBean.getBaseUrl()));
      return password;
    }
    return "";
  }

  /**
   * lock the user if he's unlocked or unlock him if he's locked
   */
  @Override
  @Transactional
  public void lockUser(List<AIUserListViewDto> usersToLock) throws UserNotFoundException {
    for (AIUserListViewDto userDto : usersToLock) {
      AIUser user = aiuserRepository.findById(userDto.getId())
              .orElseThrow(UserNotFoundException::new);

      // Delete sessions and access tokens when locking or unlocking
      
      userSessionRepository.deleteByUserId(user.getId());
      investorPortalAccessTokenRepository.deleteByUserId(user.getId());
      investorPortalAccessTokenRepository.deleteByInvPortalUserId(user.getId());
      accountAccessTokenRepository.deleteByUser(user);

      user.setEnabled(!user.isEnabled());

      if (user.isEnabled()) {
        if (user.getLastLoginDate() == null) {
          user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_CREATED);
        } else {
          user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_ACTIVATED);
        }
      } else {
        user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_LOCKED);
      }

      aiuserRepository.save(user);
    }
  }

  /**
   * Generate a password then send it in an email to the new user
   */
  @Override
  public String generateDefaultPasswordForUserAccount() {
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
    return password.toString();
  }


  /**
   * Reset the password of the user (the user reset his password when he's connected)
   */
  @Override
  public List<String> resetPassword(Principal principal, AIUserPasswordDto passwordDto)
      throws UserNotFoundException, PasswordNotMatchedException, UnchangedPasswordException {
    List<String> errorsCode = new ArrayList<>();

    Errors errors = new BeanPropertyBindingResult(passwordDto.getNewPassword(), "newPassword");
    passwordValidator.validate(new Object[]{passwordDto.getNewPassword(), principal.getName()}, errors);

    if (errors.hasErrors()) {
      errors.getAllErrors().forEach(error -> {
        errorsCode.add(error.getCode());
      });
      return errorsCode;
    }

    PasswordHistory currentUserPassword = passwordHistoryRepository.findByActiveTrueAndUser_Login(principal.getName());
    if (currentUserPassword != null) {
      if (this.checkPasswordMatch(passwordDto.getCurrentPassword(), currentUserPassword.getPassword())) {
        if (!this.checkPasswordMatch(passwordDto.getNewPassword(), currentUserPassword.getPassword())) {
          currentUserPassword.setActive(false);
          PasswordHistory newPassword = this.createNewPassword(this.encodePassword(passwordDto.getNewPassword()),
              PasswordStatusEnum.PASSWORD_RESET,
              false,
              currentUserPassword.getUser());
          passwordHistoryRepository.save(newPassword);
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
}
