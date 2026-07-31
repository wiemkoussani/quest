package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvestorAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler
    implements AuthenticationSuccessHandler {

  private final InvestorPortalSession sessionBean;

  private final InvestorPortalUserRepository ipUserRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Value("${application.investorPortalRootApplicationUrl}")
  private String investorPortalRootApplicationUrl;


  @Override
  @Transactional
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {
    InvestorPortalUser user = (InvestorPortalUser) authentication.getPrincipal();
    user.setLastLoginDate(new Date());
    user = ipUserRepository.save(user);
    sessionBean.setUser(user);
    checkAndSetActiveInvestor(user);

    String baseUrl = sessionBean.extractBaseUrl(request);
    sessionBean.setInvestorPortalRootApplicationUrl(baseUrl);
    System.out.println("Login URL captured: " + baseUrl);
    String redirectUrl = sessionBean.buildUrl("portals/investor-portal/index.html");

    setDefaultTargetUrl(redirectUrl);

    super.onAuthenticationSuccess(request, response, authentication);
  }

  void checkAndSetActiveInvestor(InvestorPortalUser user) {
    if (user.getInvestors().size() == 1) {
      Investor singleInvestor = user.getInvestors().iterator().next();
      sessionBean.setActiveInvestor(singleInvestor);
      AfricinvestEntitySummary africinvestEntitySummary = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(
          singleInvestor.getId());
      sessionBean.setIsActiveVehicleInvestor(africinvestEntitySummary.getSubType().equals("Vehicle"));

    }

  }
}
