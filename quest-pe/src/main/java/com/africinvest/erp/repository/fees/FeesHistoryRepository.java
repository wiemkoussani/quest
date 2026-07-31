package com.africinvest.erp.repository.fees;

import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.domain.userManagement.AIUser;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FeesHistoryRepository extends CrudRepository<FeesHistory, Long>,
    RevisionRepository<FeesHistory, Long, Integer> {

  @Modifying
  @Query(value = "update FeesHistory set invoiceUploadedby= null where invoiceUploadedby = ?1")
  public void updateOnUserDelete(AIUser user);

}
