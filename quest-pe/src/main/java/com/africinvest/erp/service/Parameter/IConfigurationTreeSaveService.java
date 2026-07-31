package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;
import org.springframework.transaction.annotation.Transactional;

public interface IConfigurationTreeSaveService {

  @Transactional
  void saveParameters(ConfigurationTreeDto tree);
}
