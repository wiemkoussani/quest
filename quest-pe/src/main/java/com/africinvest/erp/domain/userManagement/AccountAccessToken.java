package com.africinvest.erp.domain.userManagement;

import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AccountAccessToken {

  private static final int EXPIRATION = 60 * 24;

  private Date expiryDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String token;

  @OneToOne(targetEntity = AIUser.class, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, name = "user_id")
  private AIUser user;

  private String uniqueUrl;

  public AccountAccessToken() {

  }

  public AccountAccessToken(String token, AIUser user, String uniqueUrl) {
    super();
    this.token = token;
    this.user = user;
    this.uniqueUrl = uniqueUrl;
  }
}
