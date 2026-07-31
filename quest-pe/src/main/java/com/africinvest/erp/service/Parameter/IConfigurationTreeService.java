package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;

public interface IConfigurationTreeService {

  ConfigurationTreeDto getConfigrationTree();

  ConfigurationTreeDto saveConfigurationTree(ConfigurationTreeDto tree);

  Boolean needsAnUpdate(Long date);
}
