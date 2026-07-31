package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CompanyAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                      AuthenticationException exception) throws IOException, ServletException {
    if (exception.getClass().isAssignableFrom(BadCredentialsException.class)) {
      super.setDefaultFailureUrl("/company-portal/auth-company/#/login?wrongCredentials=1");
    } else if (exception.getClass().isAssignableFrom(LockedException.class)) {
      super.setDefaultFailureUrl("/company-portal/auth-company/#/login?lockedAccount=1");
    } else if (exception.getClass().isAssignableFrom(UsernameNotFoundException.class)) {
      super.setDefaultFailureUrl("/company-portal/auth-company/#/login?wrongCredentials=1");
    } else if (exception.getClass().isAssignableFrom(CredentialExpiredPasswordException.class)) {
      super.setDefaultFailureUrl("/company-portal/auth-company/login.html#default-password?login="
          + request.getParameter("username"));
    } else {

      super.setDefaultFailureUrl("/company-portal/auth-company/#/login?wrongCredentials=1");
    }
    this.setAllowSessionCreation(false);
    super.onAuthenticationFailure(request, response, exception);

  }
}
