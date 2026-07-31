package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.service.UserManagement.ICompanyUserService;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyUserServiceImpl implements ICompanyUserService {

  private final CompanyPortalUserRepository cpUserRepository;

  @Override
  public CompanyPortalUser save(CompanyPortalUser companyUser) {
    return cpUserRepository.save(companyUser);
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    CompanyPortalUser user = cpUserRepository.findByLoginWithRoles(username);

    if (user == null) {
      throw new UsernameNotFoundException(
          "No company portal user Found with the username" + username);
    } else {
      Set<GrantedAuthority> authorities = new HashSet<GrantedAuthority>();
      for (Role role : user.getRoles()) {
        Hibernate.initialize(role.getOperations());
      }
      // TODO manage authorities
      // authorities.addAll(user.getAuthorities());
      return user;
    }
  }
}
