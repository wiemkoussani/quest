package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.EmailEmission;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface EmailEmissionRepository extends CrudRepository<EmailEmission, Long> {


  @Query(
      "select emailEmission from EmailEmission as emailEmission join fetch emailEmission.dependencies.params where "
          + "(emailEmission.dependencies.params.id in (select alParam.id from AlertEmailParams as alParam where alParam.alert.id = ?1) and emailEmission.state = com.africinvest.erp.enumerations.EmailEmissionStateEnum.Pending) ")
  List<EmailEmission> fetchPendingEmailEmissionByAlert(Long alertId);

  @NativeQuery("SELECT * FROM email_emission WHERE ((TO_DAYS(scheduledDate) - TO_DAYS(NOW()) <= 0) AND state = 'Pending')")
  List<EmailEmission> fetchTodayEmailToSend();

  @Modifying
  @Query(
      "update EmailEmission as emailEmission set emailEmission.state = com.africinvest.erp.enumerations.EmailEmissionStateEnum.Failed where "
          + "(emailEmission.dependencies.params.id in (select alParam.id from AlertEmailParams as alParam where alParam.alert.id = ?1)) ")
  void dissociateEmailEmissionByAlert(Long alertId);

  @Query(
      "select emailEmission from EmailEmission as emailEmission join fetch emailEmission.dependencies.params where "
          + "(emailEmission.dependencies.params.id in (select param.id from ReceivableEmailParams as param where param.receivable.id = ?1) and emailEmission.state = com.africinvest.erp.enumerations.EmailEmissionStateEnum.Pending) ")
  List<EmailEmission> fetchEmailEmissionByReceivable(Long receivableId);

  @Modifying
  @Query(
      "update EmailEmission as emailEmission set emailEmission.state = com.africinvest.erp.enumerations.EmailEmissionStateEnum.Failed where "
          + "(emailEmission.dependencies.params.id in (select param.id from ReceivableEmailParams as param where param.receivable.id = ?1)) ")
  void dissociateEmailEmissionByReceivable(Long receivableId);
}
