package com.africinvest.migration.partitions.bloc40;

import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_232_0__setDefaultValueToTaskValidationRequired extends BaseJavaMigration {
  private final EntityConfigurationRepository entityConfigurationRepository = SpringUtility.getBean(
      EntityConfigurationRepository.class
  );

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<EntityConfiguration> entityConfigurations = (List<EntityConfiguration>) entityConfigurationRepository.findAll();
    entityConfigurations.forEach(entityConfiguration ->
        entityConfiguration.setTaskOpportunityValidationRequired(entityConfiguration.getRelatedEntityType().equals(AfricinvestEntityEnumType.DEAL)));
  }
}
