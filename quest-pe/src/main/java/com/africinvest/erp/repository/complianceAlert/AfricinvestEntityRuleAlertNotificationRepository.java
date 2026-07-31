package com.africinvest.erp.repository.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.AfricinvestEntityRuleAlertNotification;
import com.africinvest.erp.enumerations.AlertStateEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AfricinvestEntityRuleAlertNotificationRepository extends
    JpaRepository<AfricinvestEntityRuleAlertNotification, Long> {

  @Query(
      "select a from AfricinvestEntityRuleAlertNotification a "
          + "where ?1 in elements(a.receiverIds) "
          + "and a.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED "
          + "order by a.creationDate desc")
  Page<AfricinvestEntityRuleAlertNotification> findByReceiverIds(Long id, Pageable pageable);

  @Query(
      "select a from AfricinvestEntityRuleAlertNotification a "
          + "where ?1 in elements(a.receiverIds) "
          + "and a.state = ?2 "
          + "and a.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED "
          + "order by a.creationDate desc")
  Page<AfricinvestEntityRuleAlertNotification> findByReceiverIdsAndState(Long id,
      AlertStateEnum state, Pageable pageable);

  @Query(value = "select a from AfricinvestEntityRuleAlertNotification as a where a.id = ?1")
  AfricinvestEntityRuleAlertNotification findByNotifId(Long notifId);

  void deleteByComplianceAlertId(Long alertId);


  void deleteAllByAfricinvestEntityId(Long entityId);
}
