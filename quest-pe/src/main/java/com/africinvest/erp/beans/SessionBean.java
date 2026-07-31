package com.africinvest.erp.beans;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.net.MalformedURLException;
import java.net.URL;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class SessionBean {

  private static final String BASE_URL_SESSION_KEY = "SESSION_BASE_URL";
  private static final String UNLOCK_URL_SESSION_KEY = "SESSION_UNLOCK_URL";
  private static final String CLIENT_NAME_SESSION_KEY = "SESSION_CLIENT_NAME";
  private final AIUserRepository userRepository;
  private final ObjectProvider<HttpServletRequest> requestProvider;
  private Long cachedUserId;
  @Value("${application.rootApplicationUrl}")
  private String fallbackRootApplicationUrl;
  @Value("${application.unlockAccountUrl}")
  private String unlockAccountUrl;

  private HttpServletRequest getRequest() {
    try {
      return requestProvider.getIfAvailable();
    } catch (Exception e) {
      return null;
    }
  }

  public AIUser getUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()) {
      return null;
    }
    Object principal = auth.getPrincipal();
    String username;
    AIUser user;

    if (principal instanceof AIUser IAUser) {
      user = IAUser;
    } else if (principal instanceof UserDetails userDetails) {
      username = userDetails.getUsername();
      user = this.userRepository.findByLogin(username);
    } else if (principal instanceof String string) {
      username = string;
      user = this.userRepository.findByLogin(username);
    } else {
      return null;
    }
    return user;
  }

  public Long getUserId() {
    if (cachedUserId != null) {
      return cachedUserId;
    }
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()) {
      return null;
    }
    Object principal = auth.getPrincipal();
    String username;
    Long userId;
    if (principal instanceof AIUser IAUser) {
      userId = IAUser.getId();
    } else if (principal instanceof UserDetails userDetails) {
      username = userDetails.getUsername();
      userId = this.userRepository.findIdByLogin(username);
    } else if (principal instanceof String string) {
      username = string;
      userId = this.userRepository.findIdByLogin(username);
    } else {
      return null;
    }
    this.cachedUserId = userId;
    return cachedUserId;
  }

  public AIUser getUserRolesAndOps() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()) {
      return null;
    }
    Object principal = auth.getPrincipal();
    String username;
    AIUser user;

    if (principal instanceof AIUser IAUser) {
      user = IAUser;
    } else if (principal instanceof UserDetails userDetails) {
      username = userDetails.getUsername();
      user = this.userRepository.findByLoginWithRolesAndOperations(username);
    } else if (principal instanceof String string) {
      username = string;
      user = this.userRepository.findByLoginWithRolesAndOperations(username);
    } else {
      return null;
    }
    return user;
  }

  public String getBaseUrl() {
    try {
      HttpServletRequest req = getRequest();
      if (req == null) return fallbackRootApplicationUrl;
      HttpSession session = req.getSession(false);
      if (session != null) {
        String sessionBaseUrl = (String) session.getAttribute(BASE_URL_SESSION_KEY);
        if (sessionBaseUrl != null) {
          return sessionBaseUrl;
        }
      }
      String extractedUrl = extractBaseUrl(req);
      if (session != null) {
        session.setAttribute(BASE_URL_SESSION_KEY, extractedUrl);
      }
      return extractedUrl;
    } catch (Exception e) {
      return fallbackRootApplicationUrl;
    }
  }

  public void setBaseUrl(String baseUrl) {
    HttpServletRequest req = getRequest();
    if (req == null) return;
    req.getSession(true).setAttribute(BASE_URL_SESSION_KEY, baseUrl);
  }

  public String getClient() {
    try {
      HttpServletRequest req = getRequest();
      if (req == null) return "";
      HttpSession session = req.getSession(false);
      if (session != null) {
        String clientName = (String) session.getAttribute(CLIENT_NAME_SESSION_KEY);
        if (clientName != null) {
          return clientName;
        }
      }
      return "";
    } catch (Exception e) {
      return "";
    }
  }

  public void setClient(String clientName) {
    HttpServletRequest req = getRequest();
    if (req == null) return;
    req.getSession(true).setAttribute(CLIENT_NAME_SESSION_KEY, clientName);
  }

  public String getUnlockAccountUrl() {
    try {
      HttpServletRequest req = getRequest();
      if (req == null) return unlockAccountUrl;
      HttpSession session = req.getSession(false);
      if (session != null) {
        String sessionUnlockUrl = (String) session.getAttribute(UNLOCK_URL_SESSION_KEY);
        if (sessionUnlockUrl != null) {
          return sessionUnlockUrl;
        }
      }
      String extractedUrl = extractBaseUrl(req);
      if (session != null) {
        session.setAttribute(UNLOCK_URL_SESSION_KEY, extractedUrl + "v2/erp/account/unlockUrl/");
      }
      return extractedUrl + "v2/erp/account/unlockUrl/";
    } catch (Exception e) {
      return unlockAccountUrl;
    }
  }

  public void setUnlockAccountUrl(String unlockAccountUrl) {
    HttpServletRequest req = getRequest();
    if (req == null) return;
    req.getSession(true).setAttribute(UNLOCK_URL_SESSION_KEY, unlockAccountUrl);
  }

  public String buildUrl(String path) {
    String currentBaseUrl = getBaseUrl();
    if (currentBaseUrl.endsWith("/")) {
      currentBaseUrl = currentBaseUrl.substring(0, currentBaseUrl.length() - 1);
    }
    if (!path.startsWith("/")) {
      path = "/" + path;
    }
    return currentBaseUrl + path;
  }

  public String getRootApplicationUrl() {
    return getBaseUrl();
  }

  public String extractBaseUrl(HttpServletRequest request) {
    String requestURL = request.getRequestURL().toString();
    String requestURI = request.getRequestURI();
    String contextPath = request.getContextPath();

    int contextIndex = requestURL.indexOf(contextPath);
    if (contextIndex != -1) {
      return requestURL.substring(0, contextIndex + contextPath.length());
    }

    String scheme = request.getScheme();
    String host = request.getHeader("Host");
    if (host == null) {
      host = request.getServerName();
      int port = request.getServerPort();
      if ((scheme.equals("http") && port != 80) || (scheme.equals("https") && port != 443)) {
        host += ":" + port;
      }
    }

    return scheme + "://" + host + contextPath;
  }

  public String extractClientNameFromUrl(String baseUrl) {
    try {
      URL url = new URL(baseUrl);
      String host = url.getHost();

      if (isLocalOrIpAddress(host)) {
        return "";
      }

      if (host.startsWith("www.")) {
        host = host.substring(4);
      }

      String[] parts = host.split("\\.");

      if (parts.length < 2) {
        return host;
      }

      String clientName = host;
      return clientName;

    } catch (MalformedURLException e) {
      return extractClientNameFromPath(baseUrl);
    }
  }

  private String extractClientNameFromPath(String baseUrl) {
    try {
      if (baseUrl.contains("://")) {
        String afterProtocol = baseUrl.substring(baseUrl.indexOf("://") + 3);
        String host = afterProtocol.split("/")[0];

        if (host.contains(":")) {
          host = host.split(":")[0];
        }

        return extractClientNameFromHost(host);
      }

      return "";

    } catch (Exception e) {
      return "";
    }
  }

  private String extractClientNameFromHost(String host) {
    if (isLocalOrIpAddress(host)) {
      return "";
    }

    if (host.startsWith("www.")) {
      host = host.substring(4);
    }

    String[] parts = host.split("\\.");
    if (parts.length > 0) {
      return host;
    }

    return host;
  }

  private boolean isLocalOrIpAddress(String host) {
    if (host == null || host.isEmpty()) {
      return false;
    }

    if (host.equals("localhost") || host.equals("127.0.0.1") || host.equals("0.0.0.0")) {
      return true;
    }

    if (host.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")) {
      return true;
    }

    if (host.contains(":") && !host.contains(".")) {
      return true;
    }

    return false;
  }
}