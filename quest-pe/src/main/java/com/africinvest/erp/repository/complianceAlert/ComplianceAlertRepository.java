package com.africinvest.erp.repository.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceAlertRepository extends JpaRepository<ComplianceAlert, Long>, JpaSpecificationExecutor<ComplianceAlert> {

  List<ComplianceAlert> findByActive(Boolean active);

  @Query("select c.id from ComplianceAlert c where ?1 member c.monitoringTargets  and c.rule.scope.classPath = ?2")
  List<Long> findByMonitoringTargetsAndRuleScopeClassPath(Long id, String classPath);

  @Query("select c.id from ComplianceAlert c where  c.monitoringTargets is empty  and c.id in ?1 and c.monitoringTargetingType = com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum.INCLUDE")
  List<Long> findByMonitoringTargetsIsEmptyAndIdIn(List<Long> ids);

  @Modifying
  @NativeQuery("delete from compliance_alert__monitoring_targets where monitoringTargets = ?1 and compliance_alert_id in (?2)")
  void deleteByMonitoringIdAndComplianceAlertIds(Long id, List<Long> complianceAlertIds);

  @Query("select ca from ComplianceAlert ca where :investorId member of ca.monitoringTargets")
  List<ComplianceAlert> findByMonitoringTargetsContaining(@Param("investorId") Long investorId);

}
