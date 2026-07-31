package com.africinvest.erp.service.accessAndRightsManagment;

import com.africinvest.erp.dto.configuration.BehavioralConfigurationDto;
import com.africinvest.erp.dto.configuration.IPAddressRestrictionConfigurationDto;

public interface IAccessConfigurationService {
  public void saveBehavioralConfiguration(BehavioralConfigurationDto configdto);

  public BehavioralConfigurationDto getBehavioralConfiguration();

  public void saveIPAddressRestrictionConfiguration(IPAddressRestrictionConfigurationDto configdto);

  public IPAddressRestrictionConfigurationDto getIPAddressRestrictionConfiguration();


}
