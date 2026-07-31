package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import com.africinvest.erp.dto.userManagement.PasswordPolicySettingsDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface IPasswordPolicySettingsMapper {

  PasswordPolicySettings passwordPolicySettingsDtoToPasswordPolicySettings(PasswordPolicySettingsDto passwordPolicySettingsDto);

  PasswordPolicySettingsDto passwordPolicySettingsToPasswordPolicySettingsDto(PasswordPolicySettings passwordPolicySettings);

}
