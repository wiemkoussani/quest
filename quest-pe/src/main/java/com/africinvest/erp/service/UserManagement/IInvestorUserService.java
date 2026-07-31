package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface IInvestorUserService extends UserDetailsService {

  public InvestorPortalUser save(InvestorPortalUser user);

}
