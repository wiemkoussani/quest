package com.africinvest.erp.service.overviewFields;

import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import com.africinvest.erp.dto.workflow.EnvironmentOverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;

import java.util.List;

public interface IOverviewFieldsService {


  OverviewConfigurationDto getOverviewConfigurationByWorkflow(Long workflowDefinitionId,
                                                              Integer revisionId, String lang)
      throws WorkflowDefinitionNotFoundException;

  EnvironmentOverviewConfigurationDto getEnvironmentOverviewFieldsConfigurations(String lang);

  OverviewConfigurationDto saveOverviewConfigurationDto(
      List<OverviewFieldsDto> configurationDto);

  EnvironmentOverviewConfigurationDto saveAboutCompanyConfigurationDto(
      List<EnvironmentOverviewFieldsDto> configurationDto);

  FieldsConfigurationDto getFieldsConfigurationByKey(FieldsConfigurationEnum key);
}
