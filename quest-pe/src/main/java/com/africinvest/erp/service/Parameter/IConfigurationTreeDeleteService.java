package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;

public interface IConfigurationTreeDeleteService {

  void deleteOldTreeData(ConfigurationTreeDto tree);
}
