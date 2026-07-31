package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingRecord;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingRecordRepository extends CrudRepository<ShareholdingRecord, Long>,
    RevisionRepository<ShareholdingRecord, Long, Integer> {

  void deleteByShareholdingEvent(ShareholdingEvent event);
}
