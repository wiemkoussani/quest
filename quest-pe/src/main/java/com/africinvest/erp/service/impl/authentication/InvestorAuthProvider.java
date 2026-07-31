package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.domain.userManagement.InvestorPortalAccessToken;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.repository.userManagement.IInvestorPortalAccessTokenRepository;
import com.africinvest.erp.service.UserManagement.IInvestorUserService;
import java.util.Collection;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class InvestorAuthProvider implements AuthenticationProvider {

  public static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
  private static final long LOCK_TIMEOUT = 100000;
  private final IInvestorUserService userService;
  private final IInvestorPortalAccessTokenRepository accessTokenRepository;

  @Override
  @Transactional
  public Authentication authenticate(Authentication authentication)
      throws AuthenticationException, AccountStatusException, CredentialExpiredPasswordException {
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    String username = authentication.getName();
    String password = (String) authentication.getCredentials();
    Long tokenId = ((InvestorAuthenticationDetails) authentication.getDetails()).getTokenId();
    InvestorPortalAccessToken storedAccessToken = null;
    String token = ((InvestorAuthenticationDetails) authentication.getDetails()).getToken();

    if (tokenId != null && token != null) {
      storedAccessToken = accessTokenRepository.findById(tokenId).orElse(null);
    }

    InvestorPortalUser user;
    if (storedAccessToken != null) {
      user = storedAccessToken.getUser();
    } else {
      user = (InvestorPortalUser) userService.loadUserByUsername(username);
    }

    // if locked and time is gone
    if (isTimeGone(user.getTimeFailed())) {
      user.setLocked(false);
      user.setNbFailed(0);
      user.setTimeFailed(null);
      userService.save(user);
    }

    if (user.getNbFailed() >= MAX_FAILED_LOGIN_ATTEMPTS) {
      user.setLocked(true);
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      userService.save(user);
      throw new LockedException("Cannot loggin. Reason: the user is temporary locked");
    }

    if (!user.isEnabled()) {
      throw new LockedException("Cannot loggin. Reason: the user is locked");
    }

    if (user.getHasTemporaryAccess()) {
      Date now = new Date();
      if (now.after(user.getTemporaryAccessEndDate())) {
        throw new TemporaryAccessExpiredException("Cannot log in. Reason: the user's temporary access has expired.");
      } else if (now.before(user.getTemporaryAccessBeginDate())) {
        throw new TemporaryAccessNotStartedException("Cannot log in. Reason: the user's temporary access has not started yet.");
      }
    }

    if (user.getPasswordStatus().equals(PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED)
        && !encoder.matches(password, user.getPassword())) {
      throw new BadCredentialsException("Bad Credentials");
    }

    if (user.isMustChangedPassword()) {
      System.out.println("*********** user.isMustChangedPAssword" + user.isMustChangedPassword());
      throw new CredentialExpiredPasswordException("msg");
    } else if (storedAccessToken == null && !encoder.matches(password, user.getPassword())) {
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      userService.save(user);
      throw new BadCredentialsException("Cannot loggin. Reason: Bad Credentials");
    } else if (tokenId == null || token == null) {
      throw new InsufficientAuthenticationException("Insufficient  Authentication parameters");
    } else if (storedAccessToken == null || !token.equals(storedAccessToken.getShortToken())) {
      throw new BadCredentialsException("Bad Credentials");
    }

    // Force initialization of roles collection within transaction
    Collection<? extends GrantedAuthority> authorities = user.getAuthorities();

    return new UsernamePasswordAuthenticationToken(user, password, authorities);
  }

  private boolean isTimeGone(Date date) {
    if (date == null) {
      return false;
    }
    return new Date().getTime() - date.getTime() > LOCK_TIMEOUT;
  }

  public boolean supports(Class<?> arg0) {
    return true;
  }
}