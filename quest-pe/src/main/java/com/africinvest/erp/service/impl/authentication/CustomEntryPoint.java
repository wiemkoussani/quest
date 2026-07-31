package com.africinvest.erp.service.impl.authentication;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class CustomEntryPoint implements AuthenticationEntryPoint {

  private static final String XML_HTTP_REQUEST = "XMLHttpRequest";

  private static final String X_REQUESTED_WITH = "X-Requested-With";

  private static final String LOGIN_URL = "/africinvest-erp/login.html";

  public CustomEntryPoint() {
  }


  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response,
                       AuthenticationException exception)
      throws IOException, ServletException {

    if (true) {
      response.addHeader("WWW-Authenticate", "Basic");
    } else if (isAjax(request) && isFromRunningApp(request)) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    } else {
      response.sendRedirect(LOGIN_URL);
    }
  }

  private boolean isAjax(HttpServletRequest request) {
    return XML_HTTP_REQUEST.equals(request.getHeader(X_REQUESTED_WITH));
  }

  private boolean isFromRunningApp(HttpServletRequest request) {
    return (request.getRequestedSessionId() != null || !request.isRequestedSessionIdValid());
  }

}
