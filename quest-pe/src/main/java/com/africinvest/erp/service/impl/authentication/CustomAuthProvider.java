package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalAccessToken;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.exception.CredentialExpiredPasswordException;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.repository.parameter.BehavioralConfigurationRepository;
import com.africinvest.erp.repository.userManagement.IInvestorPortalAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.IPasswordHistoryRepository;
import com.africinvest.erp.repository.userManagement.IPasswordPolicySettingsRepository;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.UserManagement.IPasswordPolicyService;
import com.africinvest.utils.constants.TimeConstants;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomAuthProvider implements AuthenticationProvider {

  private final AIUserService userService;
  private final IPasswordHistoryRepository passwordHistoryRepository;
  private final IPasswordPolicySettingsRepository passwordPolicySettingsRepository;
  private final BehavioralConfigurationRepository behavioralConfigurationRepository;
  private final IInvestorPortalAccessTokenRepository accessTokenRepository;
  private final IPasswordPolicyService passwordPolicyService;


  @Override
  public Authentication authenticate(Authentication authentication)
      throws AuthenticationException {
    String username = authentication.getName();
    String password = (String) authentication.getCredentials();
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Safe cast - handle both InvestorAuthenticationDetails and WebAuthenticationDetails
    Long tokenId = null;
    String token = null;
    Object details = authentication.getDetails();
    if (details instanceof InvestorAuthenticationDetails investorDetails) {
      tokenId = investorDetails.getTokenId();
      token = investorDetails.getToken();
    }

    InvestorPortalAccessToken storedAccessToken = null;
    if (tokenId != null && token != null) {
      storedAccessToken = accessTokenRepository.findById(tokenId).orElse(null);
    }

    AIUser user = null;
    if (storedAccessToken != null) {
      user = storedAccessToken.getAppUser();
    } else {
      user = (AIUser) userService.loadUserByUsername(username);
    }

    username = user.getUsername();
    PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(username);
    PasswordPolicySettings passwordPolicySettings = passwordPolicySettingsRepository.findAll().get(0);
    boolean twoFAEnabled = passwordPolicySettings != null && passwordPolicySettings.isEnableTwoFA();

    if ((user.getTemporaryAccessEndDate() != null) && (user.getTemporaryAccessStartDate() != null)
        && (user.isTemporaryAccess())) {
      if ((!isAccountHasTemporaryAccess(user.getTemporaryAccessStartDate(),
          user.getTemporaryAccessEndDate()))) {
        System.out.println("this account no longer has a temporary access");
        Date now = new Date();
        if (now.after(user.getTemporaryAccessEndDate())) {
          throw new TemporaryAccessExpiredException("Cannot log in. Reason: the user's temporary access has expired.");
        } else if (now.before(user.getTemporaryAccessStartDate())) {
          throw new TemporaryAccessNotStartedException("Cannot log in. Reason: the user's temporary access has not started yet.");
        }
      } else {
        System.out.println("this account has temporary access");
      }
    }

    // if locked and time is gone
    if (isTimeGone(user.getTimeFailed(), passwordPolicySettings.getLockoutDurationMinutes())) {
      user.setLocked(false);
      user.setNbFailed(0);
      user.setTimeFailed(null);
      userService.save(user);
    }

    if (passwordPolicySettings.isEnableAccountLocking() && user.getNbFailed() >= passwordPolicySettings.getFailedLoginAttempts()) {
      user.setLocked(true);
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      userService.save(user);
      throw new LockedException("Cannot loggin. Reason: the user is temporary locked");
    }

    if (!user.isEnabled()) {
      throw new LockedException("Cannot loggin. Reason: the user is locked");
    }

    if (passwordHistory.isMustChangedPassword() || this.isPasswordExpired(passwordHistory)) {
      System.out.println("*********** user.isMustChangedPassword");
      throw new CredentialExpiredPasswordException("msg");
    } else if ((!twoFAEnabled && !encoder.matches(password, passwordHistory.getPassword()))
        || (twoFAEnabled && storedAccessToken == null && !encoder.matches(password,
        passwordHistory.getPassword()))) {
      user.setNbFailed(user.getNbFailed() + 1);
      user.setTimeFailed(new Date());
      userService.save(user);
      throw new BadCredentialsException("Cannot loggin. Reason: Bad Credentials");
    } else if (twoFAEnabled && (tokenId == null || token == null)
        && encoder.matches(password, passwordHistory.getPassword())) {
      throw new InsufficientAuthenticationException("Insufficient Authentication parameters");
    } else if (twoFAEnabled && tokenId != null && token != null
        && (storedAccessToken == null || !token.equals(storedAccessToken.getShortToken()))) {
      throw new BadCredentialsException("Bad Credentials");
    }

    Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
    return new UsernamePasswordAuthenticationToken(user.getUsername(), password, authorities);
  }

  private boolean isTimeGone(Date date, int lockedDurationMinutes) {
    if (date == null) {
      return false;
    }
    long durationInMillis = (long) lockedDurationMinutes * TimeConstants.MINUTE;
    return new Date().getTime() - date.getTime() > durationInMillis;
  }

  public boolean supports(Class<?> authentication) {
    return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }

  public LocalDate toLocalDate(Date date) {
    return LocalDate.ofInstant(date.toInstant(), ZoneId.systemDefault());
  }

  public boolean isAccountHasTemporaryAccess(Date startDate, Date endDate) {
    LocalDate today = LocalDate.now();
    LocalDate beginDate = toLocalDate(startDate);
    LocalDate finalDate = toLocalDate(endDate);
    if ((today.isAfter(beginDate) || today.isEqual(beginDate)) && (today.isBefore(finalDate)
        || today.isEqual(finalDate))) {
      return true;
    }
    return false;
  }

  public boolean isPasswordExpired(PasswordHistory passwordHistory) {
    return passwordPolicyService.isPasswordExpired(passwordHistory);
  }


}
