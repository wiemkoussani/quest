package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.BehavioralConfiguration;
import org.springframework.data.repository.CrudRepository;

public interface BehavioralConfigurationRepository extends
    CrudRepository<BehavioralConfiguration, Long> {

  BehavioralConfiguration findTopByOrderByIdDesc();

}
