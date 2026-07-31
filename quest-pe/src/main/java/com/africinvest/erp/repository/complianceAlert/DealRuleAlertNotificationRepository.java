package com.africinvest.erp.repository.complianceAlert;

import com.africinvest.erp.domain.complianceAlert.DealRuleAlertNotification;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DealRuleAlertNotificationRepository extends
    GenericDeleteRepository<DealRuleAlertNotification, Long> {

  @Query("select d from DealRuleAlertNotification d where ?1 in elements(d.receiverIds) "
      + "and d.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED order by d.creationDate desc")
  Page<DealRuleAlertNotification> findByReceiverIds(Long id, Pageable pageable);

  @Query(
      "select d from DealRuleAlertNotification d where ?1 in elements(d.receiverIds) and d.state = ?2 "
          + "and d.status != com.africinvest.erp.enumerations.AlertStatusEnum.DISCARDED order by d.creationDate desc")
  Page<DealRuleAlertNotification> findByReceiverIdsAndState(Long id, AlertStateEnum state,
      Pageable pageable);


  void deleteByComplianceAlertId(Long alertId);


  void deleteByDealId(Long dealId);

}
