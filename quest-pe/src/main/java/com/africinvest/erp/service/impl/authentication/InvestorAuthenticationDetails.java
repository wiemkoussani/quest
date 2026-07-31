package com.africinvest.erp.service.impl.authentication;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

public class InvestorAuthenticationDetails extends WebAuthenticationDetails {

  private Long tokenId;
  private String token;

  public InvestorAuthenticationDetails(HttpServletRequest request) {
    super(request);
    String tokenId = request.getParameter("tokenId");
    if (tokenId != null && !tokenId.isEmpty()) {
      this.tokenId = Long.valueOf(request.getParameter("tokenId"));
    }
    this.token = request.getParameter("token");
  }

  public Long getTokenId() {
    return tokenId;
  }

  public String getToken() {
    return token;
  }

}
