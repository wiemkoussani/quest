package com.africinvest.erp.repository.monitoring;

import com.africinvest.erp.domain.monitoring.MonitoringRunState;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MonitoringRunStateRepository extends CrudRepository<MonitoringRunState, Long> {

    Optional<MonitoringRunState> findByDealId(Long dealId);
}
