package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.InvestorPortalAccessToken;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.IInvestorPortalAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvestorAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {


  private final InvestorPortalUserRepository userRepository;

  private final IInvestorPortalAccessTokenRepository accessTokenRepository;

  private final IMailSender mailSender;

  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${application.investorPortalRootApplicationUrl}")
  private String investorPortalRootApplicationUrl;

  @Value("${application.client}")
  private String client;

  private final InvestorPortalSession sessionBean;

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException, ServletException {
    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setInvestorPortalRootApplicationUrl(baseUrl);

    if (exception.getClass().isAssignableFrom(BadCredentialsException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/#/login?wrongCredentials=1");
      super.setDefaultFailureUrl(redirectUrl);
      System.out.println(request.getParameter("username"));

    } else if (exception.getClass().isAssignableFrom(LockedException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/#/login?lockedAccount=1");
      super.setDefaultFailureUrl(redirectUrl);

    } else if (exception.getClass().isAssignableFrom(UsernameNotFoundException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/#/login?wrongCredentials=1");
      super.setDefaultFailureUrl(redirectUrl);

    } else if (exception.getClass().isAssignableFrom(InsufficientAuthenticationException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/login.html#?insufficientCredentials=1&tokenId=");
      Long accessTokenId = generateAndSendAccessToken(request.getParameter("username"));
      super.setDefaultFailureUrl(redirectUrl + accessTokenId);

    } else if (exception.getClass().isAssignableFrom(CredentialExpiredPasswordException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/login.html#default-password?login=");
      super.setDefaultFailureUrl(redirectUrl + request.getParameter("username"));

    } else if (exception.getClass().isAssignableFrom(TemporaryAccessExpiredException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/#/login?temporaryAccessExpired=1");
      super.setDefaultFailureUrl(redirectUrl);

    } else if (exception.getClass().isAssignableFrom(TemporaryAccessNotStartedException.class)) {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/#/login?temporaryAccessNotStarted=1");
      super.setDefaultFailureUrl(redirectUrl);

    } else {
      String redirectUrl = sessionBean.buildUrl("portals/auth-investor/login.html?wrongCredentials=1");
      super.setDefaultFailureUrl(redirectUrl);
    }

    super.onAuthenticationFailure(request, response, exception);

  }

  private Long generateAndSendAccessToken(String login) {
    InvestorPortalUser user = userRepository.findByLogin(login);
    InvestorPortalAccessToken accessToken = new InvestorPortalAccessToken(user);
    InvestorPortalAccessToken generatedToken = accessTokenRepository.save(accessToken);
    sendInvestorPortalAccessToken(user, generatedToken);
    return generatedToken.getId();
  }

  private void sendInvestorPortalAccessToken(InvestorPortalUser user,
      InvestorPortalAccessToken accessToken) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.INVESTOR_ACCESS_TOKEN);
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("accessToken", accessToken.getShortToken());
    extraParams.put("client", client);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Access Token");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailTo(user.getEmail());
    mail.setMailCc(new String[]{});
    mailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
  }

}
