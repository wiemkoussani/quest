package com.africinvest.erp.dto.userManagement;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordPolicySettingsDto {

  private Long id;

  private int minLength;

  private int maxLength;

  private boolean requireUppercase;

  private boolean requireLowercase;

  private boolean requireNumbers;

  private boolean requireSpecialCharacters;

  private boolean preventOldPasswordsReuse;

  private boolean enablePasswordExpiration;

  private int expirationDays;

  private int lastPasswordsNotReusedCount;

  private boolean enableAccountLocking;

  private int failedLoginAttempts;

  private int lockoutDurationMinutes;

  private boolean passwordChangeOnFirstUse;

  private boolean enableTwoFA;
}
