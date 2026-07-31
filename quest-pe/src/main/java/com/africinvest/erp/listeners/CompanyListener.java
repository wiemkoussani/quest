package com.africinvest.erp.listeners;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyOpportunityListenerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostUpdate;

@Component
public class CompanyListener {

  private static ICompanyOpportunityListenerService companyOpportunityService;

  @Autowired
  public void setCompanyOpportunityService(ICompanyOpportunityListenerService companyOpportunityService) {
    CompanyListener.companyOpportunityService = companyOpportunityService;
  }

  @PostUpdate
  public void onPostUpdate(Company company) {
    companyOpportunityService.updateCompaniesOpportunityByCompany(company);
  }


}
