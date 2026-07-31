package com.africinvest.erp.beans;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

@Component
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
public class InvestorPortalSession {

  private static final String INVESTOR_BASE_URL_SESSION_KEY = "INVESTOR_SESSION_BASE_URL";

  @Value("${application.investorPortalRootApplicationUrl}")
  private String investorPortalRootApplicationUrl;

  private InvestorPortalUser user;

  private Investor activeInvestor;

  private Boolean isActiveVehicleInvestor;

  @Autowired
  private HttpServletRequest request;

  public String getInvestorPortalRootApplicationUrl() {
    try {
      HttpSession session = request.getSession(false);
      if (session != null) {
        String sessionBaseUrl = (String) session.getAttribute(INVESTOR_BASE_URL_SESSION_KEY);
        if (sessionBaseUrl != null) {
          return sessionBaseUrl;
        }
      }
      String extractedUrl = extractBaseUrl(request);

      if (session != null) {
        session.setAttribute(INVESTOR_BASE_URL_SESSION_KEY, extractedUrl);
      }
      return extractedUrl;
    } catch (Exception e) {
      return investorPortalRootApplicationUrl;
    }
  }

  public void setInvestorPortalRootApplicationUrl(String baseUrl) {
    HttpSession session = request.getSession(true);
    session.setAttribute(INVESTOR_BASE_URL_SESSION_KEY, baseUrl);
  }

  public String buildUrl(String path) {
    String currentBaseUrl = getInvestorPortalRootApplicationUrl();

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