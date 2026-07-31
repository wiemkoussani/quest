package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingEventHeader;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingEventHeaderRepository extends
    CrudRepository<ShareholdingEventHeader, Long>,
    RevisionRepository<ShareholdingEventHeader, Long, Integer> {

  public List<ShareholdingEventHeader> findShareholdingEventHeadersByTransferTo_IdOrTransferFrom_Id(
      Long id, Long id2);

}
