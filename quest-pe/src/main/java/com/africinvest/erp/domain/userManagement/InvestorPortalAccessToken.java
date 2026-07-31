package com.africinvest.erp.domain.userManagement;

import com.africinvest.utils.constants.TimeConstants;
import java.security.SecureRandom;
import java.util.Date;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvestorPortalAccessToken {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String token;

  @Column
  private String shortToken;

  @Column
  private Date expiryDate;

  @OneToOne
  private InvestorPortalUser user;

  @OneToOne
  private AIUser appUser;

  public InvestorPortalAccessToken() {
  }

  public InvestorPortalAccessToken(InvestorPortalUser user) {
    this.user = user;
    this.token = this.generateAccessToken();
    this.shortToken = generateAccessShortToken();
    this.expiryDate = new Date(new Date().getTime() + TimeConstants.FIVE_MINUTES_IN_MILLIS);
  }

  public InvestorPortalAccessToken(AIUser user) {
    this.appUser = user;
    this.token = this.generateAccessToken();
    this.shortToken = generateAccessShortToken();
    this.expiryDate = new Date(new Date().getTime() + TimeConstants.FIVE_MINUTES_IN_MILLIS);
  }

  private String generateAccessToken() {
    String token = UUID.randomUUID().toString();
    System.out.println(
        "------------------------------------------------------------->  Token:  " + token
            + " <-----------------------------------------------------------");
    return token;
  }

  private String generateAccessShortToken() {
    SecureRandom rand = new SecureRandom();
    String shortToken = String.valueOf(rand.nextInt(TimeConstants.SHORT_TOKEN_MAX_VALUE));
    System.out.println(
        "------------------------------------------------------> Short Token:   " + shortToken
            + " <----------------------------------------------------");
    return shortToken;
  }
}
