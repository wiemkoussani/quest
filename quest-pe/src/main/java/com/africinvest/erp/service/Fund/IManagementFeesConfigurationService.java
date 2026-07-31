package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesWrapperDto;

import java.util.List;

public interface IManagementFeesConfigurationService {
  void saveConfigurations(ManagementFeesWrapperDto wrapperDto);

  List<ManagementFeesConfigurationDto> getConfigurationsByFund(Long fundId);

}
