package com.africinvest.erp.domain.userManagement;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class PasswordPolicySettings {


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private int minLength;

  @Column(nullable = false)
  private int maxLength;

  @Column(nullable = false)
  private boolean requireUppercase;

  @Column(nullable = false)
  private boolean requireLowercase;

  @Column(nullable = false)
  private boolean requireNumbers;

  @Column(nullable = false)
  private boolean requireSpecialCharacters;

  @Column(nullable = false)
  private boolean preventOldPasswordsReuse;

  @Column(nullable = false)
  private boolean enablePasswordExpiration;

  @Column(nullable = false)
  private int expirationDays;

  @Column(nullable = false)
  private int lastPasswordsNotReusedCount;

  @Column(nullable = false)
  private boolean enableAccountLocking;

  @Column(nullable = false)
  private int failedLoginAttempts;

  @Column(nullable = false)
  private int lockoutDurationMinutes;

  @Column(nullable = false)
  private boolean passwordChangeOnFirstUse;

  @Column(columnDefinition = "boolean default false")
  private boolean enableTwoFA;

}
