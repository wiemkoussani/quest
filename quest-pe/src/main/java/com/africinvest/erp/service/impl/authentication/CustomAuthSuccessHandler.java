package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.AIUserLogInfo;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import com.africinvest.erp.repository.userManagement.AIUserLogInfoRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import com.africinvest.utils.constants.PrefixConstants;
import com.africinvest.utils.constants.TimeConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CustomAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

  private static final String[] IP_HEADER_CANDIDATES = {"X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR",
      "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"};
  private final AIUserRepository aiUserRepository;
  private final AIUserLogInfoRepository aiUserLogInfoRepository;
  private final JwtService jwtService;
  private final IUserSessionService userSessionService;
  private final SessionBean sessionBean;
  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;

  @Override
  @Transactional
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
      throws IOException, ServletException {
    String username = authentication.getName();
    AIUser user = aiUserRepository.findByLogin(username);
    Long userId = user.getId();
    if (user.getAccountStatus() == UserAccountStatusEnum.ACCOUNT_CREATED) {
      aiUserRepository.updateLastLoginDateAndStatus(userId, new Date(), UserAccountStatusEnum.ACCOUNT_ACTIVATED);
    } else {
      aiUserRepository.updateLastLoginDate(userId, new Date());
    }
    AIUserLogInfo logInfo = new AIUserLogInfo();
    logInfo.setIpAddress(getClientIpAddress(request));
    logInfo.setLogDate(new Date());
    logInfo.setLoggedUser(user);
    aiUserLogInfoRepository.save(logInfo);
    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setBaseUrl(baseUrl);
    System.out.println("Login URL captured: " + baseUrl);
    String redirectUrl = sessionBean.buildUrl("/v2/erp-v2/#/");
    String unlockAccountUrl = sessionBean.buildUrl("v2/erp/account/unlockUrl/");
    String client = request.getParameter("client");
    sessionBean.setClient(client);
    if (client != null && !client.isEmpty()) {
      redirectUrl += "?client=" + client;
      unlockAccountUrl += "?client=" + client;
    }
    sessionBean.setUnlockAccountUrl(unlockAccountUrl);

    setDefaultTargetUrl(redirectUrl);

    clearOldAuthorizationCookies(request, response);

    String token = jwtService.generateToken(user.getUsername());
    Cookie cookie = new Cookie("Authorization", PrefixConstants.BEARER_TOKEN_PREFIX + token);
    response.addHeader("token", PrefixConstants.BEARER_TOKEN_PREFIX + token);
    cookie.setPath(request.getContextPath());
    cookie.setHttpOnly(true);
    if ("true".equals(request.getParameter("rememberme"))) {
      cookie.setMaxAge(TimeConstants.SECONDS_IN_YEAR);
    }
    response.addCookie(cookie);
    userSessionService.saveUserSession(user, token, getClientIpAddress(request), request);

    UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
        user.getUsername(),
        null,
        authentication.getAuthorities()
    );
    newAuth.setDetails(authentication.getDetails());
    SecurityContextHolder.getContext().setAuthentication(newAuth);

    super.onAuthenticationSuccess(request, response, newAuth);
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
        if ("Authorization".equals(existingCookie.getName())) {
          // Clear with current context path
          Cookie clearCookie = new Cookie("Authorization", "");
          clearCookie.setPath(request.getContextPath());
          clearCookie.setMaxAge(0);
          response.addCookie(clearCookie);
          // Clear with root path
          Cookie clearRootCookie = new Cookie("Authorization", "");
          clearRootCookie.setPath("/");
          clearRootCookie.setMaxAge(0);
          response.addCookie(clearRootCookie);
          // Clear with old hardcoded path
          Cookie clearQuestPeCookie = new Cookie("Authorization", "");
          clearQuestPeCookie.setPath("/quest-pe");
          clearQuestPeCookie.setMaxAge(0);
          response.addCookie(clearQuestPeCookie);
        }
      }
    }
  }
}