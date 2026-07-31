package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.converters.mappers.IPasswordPolicySettingsMapper;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.dto.userManagement.PasswordPolicySettingsDto;
import com.africinvest.erp.repository.userManagement.IPasswordPolicySettingsRepository;
import com.africinvest.erp.service.UserManagement.IPasswordPolicyService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class PasswordPolicyServiceImpl implements IPasswordPolicyService {

  private final IPasswordPolicySettingsRepository passwordPolicyRepository;
  private final IPasswordPolicySettingsMapper passwordPolicySettingsMapper;

  @Override
  public PasswordPolicySettingsDto getPasswordPolicySettings() {
    List<PasswordPolicySettings> passwordPolicySettingsList = passwordPolicyRepository.findAll();
    return passwordPolicySettingsMapper.passwordPolicySettingsToPasswordPolicySettingsDto(passwordPolicySettingsList.get(0));
  }

  @Override
  public PasswordPolicySettingsDto savePasswordPolicySettings(PasswordPolicySettingsDto passwordPolicySettingsDto) {
    PasswordPolicySettings passwordPolicySettings = passwordPolicySettingsMapper.passwordPolicySettingsDtoToPasswordPolicySettings(passwordPolicySettingsDto);
    return passwordPolicySettingsMapper.passwordPolicySettingsToPasswordPolicySettingsDto(passwordPolicyRepository.save(passwordPolicySettings));
  }

  @Override
  public boolean isPasswordExpired(PasswordHistory passwordHistory) {
    PasswordPolicySettings passwordPolicySettings = passwordPolicyRepository.findAll().get(0);
    if (passwordHistory != null && passwordPolicySettings != null && passwordPolicySettings.isEnablePasswordExpiration()) {
      Date passwordModificationDate = passwordHistory.getDateOfModification();
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(passwordModificationDate);
      calendar.add(Calendar.DAY_OF_MONTH, passwordPolicySettings.getExpirationDays());
      Date passwordExpirationDate = calendar.getTime();
      return passwordExpirationDate.before(new Date());
    }
    return false;
  }
}
