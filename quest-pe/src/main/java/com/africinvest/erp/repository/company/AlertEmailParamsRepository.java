package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.AlertEmailParams;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

public interface AlertEmailParamsRepository extends GenericDeleteRepository<AlertEmailParams, Long> {

  @Modifying
  @Query("update AlertEmailParams param set param.alert = null where param.alert.id = ?1")
  void disjointByAlertId(Long alertId);

  @Modifying
  @NativeQuery("update alert_email_params set deal_id = null where deal_id = ?1")
  void dissociateByDeal(Long dealId);
}
