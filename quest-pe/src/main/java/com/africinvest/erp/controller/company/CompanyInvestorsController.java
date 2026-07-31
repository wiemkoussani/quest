package com.africinvest.erp.controller.company;

import com.africinvest.erp.service.Company.ICompanyInvestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/investors")
public class CompanyInvestorsController {

  private final ICompanyInvestorService companyInvestorService;


  @DeleteMapping(value = "/{investorId}")
  @PreAuthorize(value = "hasPermission(#user,'removeInvestor')")
  public void deleteCompanyInvestor(@PathVariable Long investorId) {
    companyInvestorService.removeCompanyInvestor(investorId);
  }

}
