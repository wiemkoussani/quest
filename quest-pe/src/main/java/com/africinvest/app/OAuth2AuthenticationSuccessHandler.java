package com.africinvest.app;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.userManagement.AIUserLogInfoRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import com.africinvest.erp.service.impl.authentication.JwtService;
import com.africinvest.utils.constants.PrefixConstants;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

  public static final int MAX_COOKIE_AGE_SECONDS = 3600 * 24 * 365;

  private static final String[] IP_HEADER_CANDIDATES = {"X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR",
      "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};
  private final AIUserRepository aiUserRepository;
  private final AIUserLogInfoRepository aiUserLogInfoRepository;
  private final JwtService jwtService;
  private final IUserSessionService userSessionService;
  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {

    setDefaultTargetUrl(rootApplicationUrl + "/v2/erp-v2/index.html");
    String email = extractEmail(authentication);
    AIUser user = aiUserRepository.findByEmailAndDisabledFalse(email);
    if (user == null) {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.getWriter().write("User not found. Please register before logging in.");
      response.getWriter().flush();
      return;
    }

    String token = jwtService.generateToken(user.getUsername());
    Cookie cookie = new Cookie("Authorization", PrefixConstants.BEARER_TOKEN_PREFIX + token);
    response.addHeader("token", PrefixConstants.BEARER_TOKEN_PREFIX + token);
    cookie.setPath("/quest-pe");
    cookie.setHttpOnly(true);
    if ("true".equals(request.getParameter("rememberme"))) {
      cookie.setMaxAge(MAX_COOKIE_AGE_SECONDS);
    }
    response.addCookie(cookie);
    userSessionService.saveUserSession(user, token, getClientIpAddress(request), request);
    super.onAuthenticationSuccess(request, response, authentication);
  }


  private String extractEmail(Authentication authentication) {
    Object principal = authentication.getPrincipal();

    if (principal instanceof CustomOAuth2User user2) {
      return user2.getEmail();
    } else if (principal instanceof OidcUser user1) {
      return user1.getEmail();
    } else if (principal instanceof OAuth2User user) {
      return user.getAttribute("email");
    }

    throw new IllegalArgumentException("Unsupported principal type: " + principal.getClass());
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


}