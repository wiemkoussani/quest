package com.africinvest.app;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.exception.TemporaryAccessExpiredException;
import com.africinvest.erp.exception.TemporaryAccessNotStartedException;
import com.africinvest.erp.exception.UnexistingOauthUserException;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

  private final AIUserRepository aiUserRepository;

  @Override
  public OidcUser loadUser(OidcUserRequest userRequest) {
    try {
      OidcUser oidcUser = super.loadUser(userRequest);
      System.out.println(
          userRequest.getClientRegistration().getRegistrationId() +
              "   " + oidcUser.getIdToken() + "       " + oidcUser.getUserInfo());
      String registrationId = userRequest.getClientRegistration().getRegistrationId();
      System.out.println("registrationId: " + registrationId);

      String email = extractEmail(new OAuth2AuthenticationToken(oidcUser, oidcUser.getAuthorities(), registrationId));

      if (email == null) {
        throw new BadCredentialsException("OIDC user does not have an email claim");
      }

      AIUser user = aiUserRepository.findByEmailAndDisabledFalse(email);
      if (user == null) {
        throw new UnexistingOauthUserException("User not found. Please consider registering before logging in.");
      }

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

      if (!user.isEnabled()) {
        throw new LockedException("Cannot loggin. Reason: the user is locked");

      }

      return oidcUser;
    } catch (AuthenticationException ex) {
      throw ex;
    } catch (Exception ex) {
      ex.printStackTrace();
      throw ex;
    }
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

  public LocalDate toLocalDate(Date date) {
    return LocalDate.ofInstant(date.toInstant(), ZoneId.systemDefault());
  }

  private String extractEmail(Authentication authentication) {
    Object principal = authentication.getPrincipal();

    if (principal instanceof CustomOAuth2User user2) {
      return user2.getEmail();
    } else if (principal instanceof OidcUser user1) {
      return user1.getEmail();
    } else if (principal instanceof OAuth2User user) {
      return user.getAttribute("email");
    }

    throw new IllegalArgumentException("Unsupported principal type: " + principal.getClass());
  }
}
