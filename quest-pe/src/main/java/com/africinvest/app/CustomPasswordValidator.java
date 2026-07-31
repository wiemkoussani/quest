package com.africinvest.app;

import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.repository.userManagement.IPasswordHistoryRepository;
import com.africinvest.erp.repository.userManagement.IPasswordPolicySettingsRepository;
import com.africinvest.utils.constants.RegexConstants;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@RequiredArgsConstructor
@Component
public class CustomPasswordValidator implements Validator {

  private final IPasswordPolicySettingsRepository passwordPolicySettingsRepository;
  private final IPasswordHistoryRepository passwordHistoryRepository;

  @Override
  public boolean supports(Class<?> clazz) {
    return String.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    Object[] args = (Object[]) target;
    String password = (String) args[0];
    String currentUserLogin = (String) args[1];

    PasswordPolicySettings settings = retrievePasswordPolicySettings();

    this.validateLength(password, settings.getMinLength(), settings.getMaxLength(), errors);
    this.validateCase(password, settings.isRequireUppercase(), settings.isRequireLowercase(), errors);
    this.validateNumber(password, settings.isRequireNumbers(), errors);
    this.validateSpecialCharacters(password, settings.isRequireSpecialCharacters(), errors);
    this.validatePasswordReuse(password, currentUserLogin, errors);
  }

  private void validateLength(String password, int minLength, int maxLength, Errors errors) {
    if (password.length() <= minLength || password.length() >= maxLength) {
      errors.reject("password.length");
    }
  }

  private void validateCase(String password, boolean requireUppercase, boolean requireLowercase, Errors errors) {
    if (requireUppercase && !password.matches(RegexConstants.CONTAINS_UPPERCASE)) {
      errors.reject("password.uppercase");
    }
    if (requireLowercase && !password.matches(RegexConstants.CONTAINS_LOWERCASE)) {
      errors.reject("password.lowercase");
    }
  }

  private void validateNumber(String password, boolean requireNumbers, Errors errors) {
    if (requireNumbers && !password.matches(RegexConstants.CONTAINS_NUMBER)) {
      errors.reject("password.number");
    }
  }

  private void validateSpecialCharacters(String password, boolean requireSpecialCharacters, Errors errors) {
    if (requireSpecialCharacters && password.matches(RegexConstants.ONLY_ALPHANUMERIC_AND_SPACE)) {
      errors.reject("password.specialCharacter");
    }
  }

  private void validatePasswordReuse(String password, String currentUserLogin, Errors errors) {
    PasswordPolicySettings settings = retrievePasswordPolicySettings();
    if (!settings.isPreventOldPasswordsReuse()) {
      return;
    }

    int lastPasswordsNotReusedCount = settings.getLastPasswordsNotReusedCount();
    List<String> pastPasswords = passwordHistoryRepository.getLastNPasswordsUserShouldNotUse(currentUserLogin, lastPasswordsNotReusedCount);

    if (pastPasswords.stream().anyMatch(oldPassword -> new BCryptPasswordEncoder().matches(password, oldPassword))) {
      errors.reject("password.passwordReuse");
    }
  }

  private PasswordPolicySettings retrievePasswordPolicySettings() {
    List<PasswordPolicySettings> settings = passwordPolicySettingsRepository.findAll();
    if (settings.isEmpty()) {
      throw new IllegalStateException("Password Policy Settings not found!");
    }
    return settings.get(0);
  }
}