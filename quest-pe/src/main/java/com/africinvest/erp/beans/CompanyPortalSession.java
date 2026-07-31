package com.africinvest.erp.beans;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CompanyPortalSession {

  private static final String COMPANY_BASE_URL_SESSION_KEY = "COMPANY_SESSION_BASE_URL";

  @Value("${application.companyPortalRootApplicationUrl}")
  private String companyPortalRootApplicationUrl;

  private HttpServletRequest request;

  private CompanyPortalUserRepository companyPortalUserRepository;

  public CompanyPortalUser getUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()) {
      return null;
    }
    Object principal = auth.getPrincipal();
    String username;
    CompanyPortalUser user;

    if (principal instanceof CompanyPortalUser CompanyPortalUser) {
      user = CompanyPortalUser;
    } else if (principal instanceof UserDetails userDetails) {
      username = userDetails.getUsername();
      user = this.companyPortalUserRepository.findByLogin(username);
    } else if (principal instanceof String string) {
      username = string;
      user = this.companyPortalUserRepository.findByLogin(username);
    } else {
      return null;
    }
    return user;
  }


  public String getCompanyPortalRootApplicationUrl() {
    try {
      HttpSession session = request.getSession(false);
      if (session != null) {
        String sessionBaseUrl = (String) session.getAttribute(COMPANY_BASE_URL_SESSION_KEY);
        if (sessionBaseUrl != null) {
          return sessionBaseUrl;
        }
      }
      String extractedUrl = extractBaseUrl(request);

      if (session != null) {
        session.setAttribute(COMPANY_BASE_URL_SESSION_KEY, extractedUrl);
      }
      return extractedUrl;
    } catch (Exception e) {
      return companyPortalRootApplicationUrl;
    }
  }

  public void setCompanyPortalRootApplicationUrl(String baseUrl) {
    HttpSession session = request.getSession(true);
    session.setAttribute(COMPANY_BASE_URL_SESSION_KEY, baseUrl);
  }

  public String buildUrl(String path) {
    String currentBaseUrl = getCompanyPortalRootApplicationUrl();

    if (currentBaseUrl.endsWith("/")) {
      currentBaseUrl = currentBaseUrl.substring(0, currentBaseUrl.length() - 1);
    }

    if (!path.startsWith("/")) {
      path = "/" + path;
    }

    return currentBaseUrl + path;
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
}
