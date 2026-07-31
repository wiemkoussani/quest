package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.AccountAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.HostAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.UserManagement.IInvestorUserService;
import com.africinvest.utils.mailing.MailSenderUtils;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of the user service used to manage users
 **/

@Service
@Transactional
@RequiredArgsConstructor
public class InvestorUserServiceImpl implements IInvestorUserService {

  private final InvestorPortalUserRepository userRepository;
  private final AccountAccessTokenRepository accountAccessTokenRepository;
  private final HostAccessTokenRepository hostAccessTokenRepository;
  private final MailSenderUtils mailUtils;
  Logger logger = LoggerFactory.getLogger(InvestorUserServiceImpl.class);
  @Value("${application.unlockAccountUrl}")
  private String unlockAccountUrl;

  @Override
  public UserDetails loadUserByUsername(String username) {
    InvestorPortalUser user = userRepository.findByLoginWithRoles(username);

    if (user == null) {
      throw new UsernameNotFoundException("No user Found with the username" + username);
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

  public InvestorPortalUser save(InvestorPortalUser user) {
    return userRepository.save(user);
  }

}
