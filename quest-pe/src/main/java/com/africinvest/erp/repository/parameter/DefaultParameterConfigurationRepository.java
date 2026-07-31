package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.DefaultParameterConfiguration;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DefaultParameterConfigurationRepository extends
    CrudRepository<DefaultParameterConfiguration, Long>,
    RevisionRepository<DefaultParameterConfiguration, Long, Integer> {

  List<DefaultParameterConfiguration> findAll();

}
