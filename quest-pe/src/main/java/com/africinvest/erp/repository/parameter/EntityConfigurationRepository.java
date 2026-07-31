package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface EntityConfigurationRepository extends CrudRepository<EntityConfiguration, Long>,
    RevisionRepository<EntityConfiguration, Long, Integer> {

  EntityConfiguration findByRelatedEntityType(AfricinvestEntityEnumType type);

}
