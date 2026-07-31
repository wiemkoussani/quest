package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomLogoutHandler implements LogoutHandler {

  private final SessionBean sessionBean;
  private final IUserSessionService userSessionService;
  private final JwtService jwtService;

  @Override
  public void logout(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) {

    Cookie authCookie = new Cookie("Authorization", "");
    authCookie.setPath(request.getContextPath());
    authCookie.setMaxAge(0);
    authCookie.setHttpOnly(true);
    response.addCookie(authCookie);

    Cookie rootAuthCookie = new Cookie("Authorization", "");
    rootAuthCookie.setPath("/");
    rootAuthCookie.setMaxAge(0);
    rootAuthCookie.setHttpOnly(true);
    response.addCookie(rootAuthCookie);

    try {
      String token = jwtService.extractTokenFromRequest(request);
      if (token != null && !token.isEmpty()) {
        userSessionService.deleteSessionByToken(token);
      }
    } catch (Exception e) {
      System.err.println("Failed to delete session: " + e.getMessage());
    }
  }

  public SessionBean getSessionBean() {
    return sessionBean;
  }
}