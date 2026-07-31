package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface ICompanyUserService extends UserDetailsService {

  public CompanyPortalUser save(CompanyPortalUser companyUser);
}
