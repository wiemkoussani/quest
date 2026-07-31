package com.africinvest.app;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.exception.UnexistingOauthUserException;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler implements AuthenticationFailureHandler {

  private final SessionBean sessionBean;

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException, ServletException {

    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setBaseUrl(baseUrl);
    String client = request.getParameter("client");
    if (exception.getClass().isAssignableFrom(UnexistingOauthUserException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?unexistingOauthUser=1");
      setFailureRedirectWithClient(redirectUrl, client);

    } else if (exception.getClass().isAssignableFrom(LockedException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?lockedAccount=1");
      setFailureRedirectWithClient(redirectUrl, client);

    } else if (exception.getClass().isAssignableFrom(TemporaryAccessExpiredException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?temporaryAccessExpired=1");
      super.setDefaultFailureUrl(redirectUrl);

    } else if (exception.getClass().isAssignableFrom(TemporaryAccessNotStartedException.class)) {
      String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login?temporaryAccessNotStarted=1");
      super.setDefaultFailureUrl(redirectUrl);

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
}