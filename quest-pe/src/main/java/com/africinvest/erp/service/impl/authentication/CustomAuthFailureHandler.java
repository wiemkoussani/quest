package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalAccessToken;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.IInvestorPortalAccessTokenRepository;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CustomAuthFailureHandler extends SimpleUrlAuthenticationFailureHandler {

  private final AIUserRepository userRepository;
  private final IInvestorPortalAccessTokenRepository accessTokenRepository;
  private final IMailSender mailSender;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;
  @Value("${application.client}")
  private String client;

  private final SessionBean sessionBean;

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException, ServletException {
    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setBaseUrl(baseUrl);
    String unlockAccountUrl = sessionBean.buildUrl("v2/erp/account/unlockUrl/");
    sessionBean.setUnlockAccountUrl(unlockAccountUrl);

    String client = request.getParameter("client");

    if (exception.getClass().isAssignableFrom(BadCredentialsException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?wrongCredentials=1");
      setFailureRedirectWithClient(redirectUrl, client);

    } else if (exception.getClass().isAssignableFrom(LockedException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?lockedAccount=1");
      setFailureRedirectWithClient(redirectUrl, client);

    } else if (exception.getClass().isAssignableFrom(UsernameNotFoundException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?wrongCredentials=1");
      setFailureRedirectWithClient(redirectUrl, client);

    } else if (exception.getClass().isAssignableFrom(CredentialExpiredPasswordException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/login.html#default-password?login=");
      setFailureRedirectWithClient(redirectUrl + request.getParameter("username"), client);

    } else if (exception.getClass().isAssignableFrom(InsufficientAuthenticationException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/login.html#?insufficientCredentials=1&tokenId=");
      Long accessTokenId = generateAndSendAccessToken(request.getParameter("username"));
      setFailureRedirectWithClient(redirectUrl + accessTokenId, client);
    } else {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?wrongCredentials=1");
      setFailureRedirectWithClient(redirectUrl, client);
    }
    this.setAllowSessionCreation(false);
    super.onAuthenticationFailure(request, response, exception);

  }

  private void setFailureRedirectWithClient(String redirectUrl, String client) {
    if (client != null && !client.isEmpty()) {
      redirectUrl += "&client=" + client;
    }
    super.setDefaultFailureUrl(redirectUrl);
  }

  private Long generateAndSendAccessToken(String login) {
    AIUser user = userRepository.findByLogin(login);
    InvestorPortalAccessToken accessToken = new InvestorPortalAccessToken(user);
    InvestorPortalAccessToken generatedToken = accessTokenRepository.save(accessToken);
    sendQuestAccessToken(user, generatedToken);
    return generatedToken.getId();
  }

  private void sendQuestAccessToken(AIUser user, InvestorPortalAccessToken accessToken) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.QUEST_ACCESS_TOKEN);
    String calledClass = this.getClass().getSimpleName();
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("accessToken", accessToken.getShortToken());
    extraParams.put("client", client);
    extraParams.put("applicationBaseUrl", sessionBean.getBaseUrl());
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Access Token");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailTo(user.getEmail());
    mail.setMailCc(new String[]{});
    mailSender.sendMailFromClass(mail, calledClass);
  }

}
