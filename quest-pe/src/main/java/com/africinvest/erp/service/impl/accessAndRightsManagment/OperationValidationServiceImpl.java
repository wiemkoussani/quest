package com.africinvest.erp.service.impl.accessAndRightsManagment;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.dto.configuration.EntityConfigurationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.service.accessAndRightsManagment.IOperationValidationService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ITaskOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperationValidationServiceImpl implements IOperationValidationService {

  private final ParameterMapper parameterMapper;
  private final EntityConfigurationRepository deleteConfigurationReferredUserRepository;

  private final ITaskOpportunityService taskOpportunityService;

  @Override
  @Transactional
  public void saveDeleteConfiguration(List<EntityConfigurationDto> configsDto) {
    List<EntityConfiguration> configs = configsDto.stream()
        .map(parameterMapper::entityConfigurationDtoToEntityConfiguration)
        .collect(Collectors.toList());
    Optional<EntityConfiguration> dealEntityConfiguration = configs
        .stream()
        .filter(entityConfiguration -> entityConfiguration.getRelatedEntityType().equals(AfricinvestEntityEnumType.DEAL)).findFirst();

    taskOpportunityService.updateTasksOpportunities(dealEntityConfiguration.orElse(null));
    deleteConfigurationReferredUserRepository.saveAll(configs);

  }

  @Override
  @Transactional
  public List<EntityConfigurationDto> getDeleteConfigurations() {
    List<EntityConfiguration> configs = (List<EntityConfiguration>) deleteConfigurationReferredUserRepository
        .findAll();
    return configs.stream()
        .map(parameterMapper::entityConfigurationToEntityConfigurationDto)
        .collect(Collectors.toList());
  }
}
