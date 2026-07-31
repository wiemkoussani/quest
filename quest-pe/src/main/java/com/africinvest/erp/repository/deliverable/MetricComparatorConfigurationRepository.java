package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.MetricComparatorConfiguration;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface MetricComparatorConfigurationRepository extends
    CrudRepository<MetricComparatorConfiguration, Long> {

  List<MetricComparatorConfiguration> findAllByCategory(Parameter parameter);
}
