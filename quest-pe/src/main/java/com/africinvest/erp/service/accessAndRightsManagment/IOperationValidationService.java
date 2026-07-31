package com.africinvest.erp.service.accessAndRightsManagment;

import com.africinvest.erp.dto.configuration.EntityConfigurationDto;

import java.util.List;

public interface IOperationValidationService {


  public void saveDeleteConfiguration(List<EntityConfigurationDto> configsdto);


  public List<EntityConfigurationDto> getDeleteConfigurations();
}
