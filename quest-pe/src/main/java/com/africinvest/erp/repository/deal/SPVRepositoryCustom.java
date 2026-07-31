package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.FinancialSPV;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import java.util.List;
import org.springframework.data.domain.Page;

public interface SPVRepositoryCustom {

  Page getRemovedSPV(int page, int itemPerPage);

  List<FinancialSPV> getRemovedFinancials(Long id, Integer revisionNumber);

  List<ShareholdingEvent> findAllEventsBySPVAtSpecificRevision(Long spvId, Integer revisionId);

}
