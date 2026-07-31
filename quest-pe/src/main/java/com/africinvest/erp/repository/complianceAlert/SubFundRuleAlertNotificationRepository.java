package com.africinvest.erp.repository.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.AfricinvestEntityRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.DealRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.SubFundRuleAlertNotification;
import com.africinvest.erp.enumerations.AlertStateEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SubFundRuleAlertNotificationRepository extends
    JpaRepository<SubFundRuleAlertNotification, Long> {

  @Query("select d from SubFundRuleAlertNotification d where ?1 in elements(d.receiverIds) "
      + "and d.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED order by d.creationDate desc")
  Page<SubFundRuleAlertNotification> findByReceiverIds(Long id, Pageable pageable);

  @Query(
      "select d from SubFundRuleAlertNotification d where ?1 in elements(d.receiverIds) and d.state = ?2 "
          + "and d.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED order by d.creationDate desc")
  Page<SubFundRuleAlertNotification> findByReceiverIdsAndState(Long id, AlertStateEnum state,
      Pageable pageable);

  @Query(value = "select a from SubFundRuleAlertNotification as a where a.id = ?1")
  SubFundRuleAlertNotification findByNotifId(Long notifId);

  void deleteByComplianceAlertId(Long alertId);


  void deleteBySubFundId(Long subFundId);

}
