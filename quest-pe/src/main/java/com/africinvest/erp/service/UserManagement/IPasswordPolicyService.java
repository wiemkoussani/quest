package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.dto.userManagement.PasswordPolicySettingsDto;

public interface IPasswordPolicyService {
  PasswordPolicySettingsDto getPasswordPolicySettings();

  PasswordPolicySettingsDto savePasswordPolicySettings(PasswordPolicySettingsDto passwordPolicySettingsDto);

  boolean isPasswordExpired(PasswordHistory passwordHistory);
}
