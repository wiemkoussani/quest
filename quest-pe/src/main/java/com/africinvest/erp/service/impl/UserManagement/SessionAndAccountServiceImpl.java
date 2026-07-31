package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.AccountAccessToken;
import com.africinvest.erp.domain.userManagement.HostAccessToken;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.AccountAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.HostAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.UserManagement.ISessionAndAccountService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class SessionAndAccountServiceImpl implements ISessionAndAccountService {
  final InvestorPortalUserRepository ipUserRepository;
  private final AIUserRepository userRepository;
  private final AccountAccessTokenRepository accountAccessTokenRepository;
  private final HostAccessTokenRepository hostAccessTokenRepository;
  Logger logger = LoggerFactory.getLogger(SessionAndAccountServiceImpl.class);

  public boolean validateUniqueUnlockUrl(String uniqueUrl) {
    Long count = accountAccessTokenRepository.countByUniqueUrl(uniqueUrl);
    boolean valid = false;
    if (count == 1) {
      valid = true;
    }
    return valid;
  }

  public String UnlockUserAccount(String uniqueUrl, String token) {
    String tokenForKnownHost = null;
    String username = this.validateUnlockTokenAndReturnUsername(uniqueUrl, token);
    if (username != null) {
      try {
        userRepository.unlockAccountByUsername(username);
        tokenForKnownHost = this.generateTokenforUserHost(username);
      } catch (UserNotFoundException exception) {
        logger.error("Cannot find User with username", exception);
      }
    }
    // TODO throw exception if user not found
    return tokenForKnownHost;
  }

  private String validateUnlockTokenAndReturnUsername(String uniqueUrl, String token) {
    String username = null;
    AccountAccessToken accessToken = accountAccessTokenRepository.findByUniqueUrl(uniqueUrl);
    if (accessToken != null) {
      if (accessToken.getToken().equals(token)) {
        username = accessToken.getUser().getLogin();
        accountAccessTokenRepository.delete(accessToken);
      }
    }
    return username;
  }

  public String generateTokenforUserHost(String username) throws UserNotFoundException {
    AIUser user = userRepository.findByLogin(username);
    if (user == null) {
      throw new UserNotFoundException();
    }
    String token = UUID.randomUUID().toString();
    this.createAccessTokenForUserHost(user, token);
    return token;
  }

  private void createAccessTokenForUserHost(AIUser user, String token) {
    HostAccessToken myToken = new HostAccessToken(token, user);
    hostAccessTokenRepository.save(myToken);
  }

}
