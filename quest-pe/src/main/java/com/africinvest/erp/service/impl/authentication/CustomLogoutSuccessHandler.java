package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.SessionBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

  private final SessionBean sessionBean;
  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;

  @Override
  public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
      throws IOException, ServletException {
    String client = request.getParameter("client");
    String redirectUrl = sessionBean.buildUrl("/v2/auth/#/login");

    if (client != null && !client.isEmpty()) {
      redirectUrl += "?client=" + client;
    }

    response.sendRedirect(redirectUrl);
  }
}