package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.repository.userManagement.IPasswordHistoryRepository;
import com.africinvest.erp.repository.userManagement.IPasswordPolicySettingsRepository;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import com.africinvest.utils.constants.PrefixConstants;
import com.africinvest.utils.constants.TimeConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.function.Function;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class JwtService {

  private final Logger logger = LoggerFactory.getLogger(JwtService.class);
  private final IPasswordHistoryRepository passwordHistoryRepository;
  private final IPasswordPolicySettingsRepository passwordPolicySettingsRepository;
  private final IUserSessionService userSessionService;

  private String secret = "XuKlsnuXvq+MPgQbMEzK7xCoIFy4y0nwVUTvLoy0aBc=";

  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  public Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  public Boolean extractScreenLocked(String token) {
    Claims claims = extractAllClaims(token);
    return claims.get("screenLocked", Boolean.class);
  }

  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    if (claims == null) {
      return null;
    }
    return claimsResolver.apply(claims);
  }

  private Claims extractAllClaims(String token) {
    try {
      return Jwts.parser()
          .verifyWith(getSigningKey())
          .build()
          .parseSignedClaims(token)
          .getPayload();
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
    return null;
  }

  private SecretKey getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  private Boolean isTokenExpired(String token) {
    Date expiration = extractExpiration(token);
    if (expiration == null) {
      return true;
    }
    return expiration.before(new Date());
  }

  public String
  generateToken(String username) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("screenLocked", false);
    return createToken(claims, username);
  }

  private String createToken(Map<String, Object> claims, String subject) {
    return Jwts.builder().setClaims(claims).setSubject(subject)
        .setIssuedAt(new Date(System.currentTimeMillis()))
        .setExpiration(
            new Date(System.currentTimeMillis() + (TimeConstants.HUNDRED_DAY * TimeConstants.SECONDS_IN_YEAR * TimeConstants.SECOND)))
        .signWith(SignatureAlgorithm.HS256, secret).compact();
  }

  public Boolean validateToken(String token, UserDetails userDetails) {
    final String username = extractUsername(token);
    return (username.equals(userDetails.getUsername())
        && !isTokenExpired(token)
        && !isPasswordExpired(token)
        && isSessionValid(token));
  }

  private boolean isSessionValid(String token) {
    return userSessionService.existsSessionByToken(token);
  }

  public Date extractCurrentUserPasswordExpirationDate(String subject) {
    PasswordHistory passwordHistory = passwordHistoryRepository.findByActiveTrueAndUser_Login(subject);
    PasswordPolicySettings passwordPolicySettings = passwordPolicySettingsRepository.findAll().get(0);
    if (passwordHistory != null && passwordPolicySettings != null && passwordPolicySettings.isEnablePasswordExpiration()) {
      Date passwordModificationDate = passwordHistory.getDateOfModification();
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(passwordModificationDate);
      calendar.add(Calendar.DAY_OF_MONTH, passwordPolicySettings.getExpirationDays());
      return calendar.getTime();
    }
    return null;
  }

  public boolean isPasswordExpired(String token) {
    String login = Objects.requireNonNull(this.extractAllClaims(token)).getSubject();
    Date passwordExpirationDate = this.extractCurrentUserPasswordExpirationDate(login);
    return passwordExpirationDate != null && passwordExpirationDate.before(new Date());
  }

  public String extractTokenFromRequest(HttpServletRequest request) {

    String authHeaderName = "Authorization";

    Cookie[] cookies = request.getCookies();
    Cookie authorizationCookie = cookies == null ? null : Arrays.stream(cookies)
        .filter(cookie -> cookie.getName().equals(authHeaderName))
        .findFirst().orElse(null);

    String authorizationHeader =
        authorizationCookie == null ? null : authorizationCookie.getValue();
    if (authorizationHeader == null) {
      authorizationHeader = request.getHeader(authHeaderName);
    }

    if (authorizationHeader != null && authorizationHeader.startsWith(PrefixConstants.BEARER_TOKEN_PREFIX)) {
      return authorizationHeader.substring(PrefixConstants.BEARER_TOKEN_PREFIX.length());
    }
    return null;
  }

}