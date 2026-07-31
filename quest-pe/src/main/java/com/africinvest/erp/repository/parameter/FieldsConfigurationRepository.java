package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.FieldsConfiguration;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import org.springframework.data.repository.CrudRepository;

public interface FieldsConfigurationRepository extends CrudRepository<FieldsConfiguration, Long> {

  FieldsConfiguration findByFieldKey(FieldsConfigurationEnum key);
}
