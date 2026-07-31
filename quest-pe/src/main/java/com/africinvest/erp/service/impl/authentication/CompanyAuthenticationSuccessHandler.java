package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import com.africinvest.utils.constants.PrefixConstants;
import com.africinvest.utils.constants.TimeConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
@RequiredArgsConstructor
public class CompanyAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler
    implements AuthenticationSuccessHandler {

  private static final String[] IP_HEADER_CANDIDATES = {"X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR",
      "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};

  private final JwtService jwtService;
  private final IUserSessionService userSessionService;
  private final CompanyPortalSession sessionBean;

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {

    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setCompanyPortalRootApplicationUrl(baseUrl);
    System.out.println("Login URL captured: " + baseUrl);
    String redirectUrl = sessionBean.buildUrl("/company-portal/company-portal/index.html");

    setDefaultTargetUrl(redirectUrl);

    CompanyPortalUser user = (CompanyPortalUser) authentication.getPrincipal();

    clearOldAuthorizationCookies(request, response);

    String token = jwtService.generateToken(user.getUsername());
    Cookie cookie = new Cookie("companyPortal_Authorization", PrefixConstants.BEARER_TOKEN_PREFIX + token);
    cookie.setPath(request.getContextPath()); // Use dynamic context path instead of hardcoded
    cookie.setHttpOnly(true);
    if ("true".equals(request.getParameter("rememberme"))) {
      cookie.setMaxAge(TimeConstants.SECONDS_IN_YEAR);
    }
    response.addCookie(cookie);
    userSessionService.saveCPUserSession(user, token, getClientIpAddress(request), request);
    super.onAuthenticationSuccess(request, response, authentication);
  }

  private String getClientIpAddress(HttpServletRequest request) {
    for (String header : IP_HEADER_CANDIDATES) {
      String ip = request.getHeader(header);
      if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
        return ip;
      }
    }
    return request.getRemoteAddr();
  }

  private void clearOldAuthorizationCookies(HttpServletRequest request, HttpServletResponse response) {
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
      for (Cookie existingCookie : cookies) {
        if ("companyPortal_Authorization".equals(existingCookie.getName())) {
          // Clear with current context path
          Cookie clearCookie = new Cookie("companyPortal_Authorization", "");
          clearCookie.setPath(request.getContextPath());
          clearCookie.setMaxAge(0);
          clearCookie.setHttpOnly(true);
          response.addCookie(clearCookie);
          // Clear with root path
          Cookie clearRootCookie = new Cookie("companyPortal_Authorization", "");
          clearRootCookie.setPath("/");
          clearRootCookie.setMaxAge(0);
          clearRootCookie.setHttpOnly(true);
          response.addCookie(clearRootCookie);
          // Clear with old hardcoded path
          Cookie clearQuestPeCookie = new Cookie("companyPortal_Authorization", "");
          clearQuestPeCookie.setPath("/quest-pe");
          clearQuestPeCookie.setMaxAge(0);
          clearQuestPeCookie.setHttpOnly(true);
          response.addCookie(clearQuestPeCookie);
        }
      }
    }
  }
}