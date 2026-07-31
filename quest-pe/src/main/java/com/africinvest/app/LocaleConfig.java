package com.africinvest.app;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.service.UserManagement.AIUserService;
import jakarta.annotation.PostConstruct;
import java.util.Date;
import java.util.TimeZone;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class LocaleConfig {

  private final SessionBean sessionBean;

  private final AIUserService userService;

  @PostConstruct
  public void init() {

    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    System.out.println("Date in UTC: " + new Date().toString());
  }

  //@Bean
  public FilterRegistrationBean someFilterRegistration() {

    FilterRegistrationBean registration = new FilterRegistrationBean();
    registration.setFilter(new ExportImportFilter(sessionBean, userService));
    registration.addUrlPatterns("/v2/erp/files/download/", "/v2/erp/importCompany",
        "/v2/erp/otherCompanies/importOtherCompanies", "/v2/erp/funds/sendFileToImportService",
        "/v2/erp/investors/sendFileToImportService", "/v2/erp/loans/importLoan",
        "/v2/erp/contacts/sendFileToImportService", "/v2/erp/dealCompany/importDeal"
        , "/v2/erp/capital-call-and-dist/import",
        "/v2/erp/fundCashflows/sendFileToImportService", "/v2/erp/shareholding/v2/import");
    registration.addInitParameter("paramName", "paramValue");
    registration.setOrder(1);
    return registration;
  }
}
