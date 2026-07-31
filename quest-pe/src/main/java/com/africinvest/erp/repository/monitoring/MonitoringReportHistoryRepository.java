package com.africinvest.erp.repository.monitoring;

import com.africinvest.erp.domain.monitoring.MonitoringReportHistory;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoringReportHistoryRepository extends CrudRepository<MonitoringReportHistory, Long> {

    List<MonitoringReportHistory> findByCompanyNameIgnoreCaseOrderByGeneratedAtDesc(String companyName);

    Optional<MonitoringReportHistory> findFirstByCompanyNameIgnoreCaseOrderByGeneratedAtDesc(String companyName);
}
