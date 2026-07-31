package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import com.africinvest.erp.service.UserManagement.ICompanyUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class CompanyAuthProvider implements AuthenticationProvider {

  private static final long LOCK_TIMEOUT = 120000;
  public static final int ALLOWED_FAILED_ATTEMPTS = 5;

  private final ICompanyUserService cpUserService;

  @Override
  public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    String username = authentication.getName();
    String password = (String) authentication.getCredentials();
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    final CompanyPortalUser user = (CompanyPortalUser) cpUserService.loadUserByUsername(username);

    // if locked and time is gone
    if (isTimeGone(user.getTimeFailed())) {
      user.setLocked(false);
      user.setNbFailed(0);
      user.setTimeFailed(null);
      cpUserService.save(user);
    }

    if (user.getNbFailed() >= ALLOWED_FAILED_ATTEMPTS) {
      user.setLocked(true);
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      cpUserService.save(user);
      throw new LockedException("Cannot loggin. Reason: the user is temporary locked");
    }
    if (!user.isEnabled()) {
      throw new LockedException("Cannot loggin. Reason: the user is locked");
    }

    if (user.isMustChangedPassword()) {
      System.out.println("*********** user.isMustChangedPAssword" + user.isMustChangedPassword());
      throw new CredentialExpiredPasswordException("msg");
    } else if (!encoder.matches(password, user.getPassword())) {
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      cpUserService.save(user);
      throw new BadCredentialsException("Cannot loggin. Reason: Bad Credentials");
    }

    Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
    return new UsernamePasswordAuthenticationToken(user, password, authorities);
  }

  private boolean isTimeGone(Date date) {
    if (date == null) {
      return false;
    }
    return new Date().getTime() - date.getTime() > LOCK_TIMEOUT;
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return true;
  }
}
