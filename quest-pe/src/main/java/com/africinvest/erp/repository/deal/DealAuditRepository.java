package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.history.Revision;

public interface DealAuditRepository {

  Page getRemovedDeals(int page, int itemPerPage);

  Revision getLastUpdatedDeal(Long id);

  Deal findDealAtSpecificRevision(Long dealId, Integer revisionId);

  List<Stakeholder> findDealStakeholdersAtSpecificRevision(Long dealId, Integer revisionId);

  ExitOutlook findDealExitOutlookAtSpecificRevision(Long dealId, Integer revisionId);

  List<ProcessInstance> findDealProcessInstancesAtSpecificRevision(List<Long> ids, Integer revisionId);

  DynamicStatusModificationRequest findDynamicStatusModificationRequestAtSpecificRevision(
      Long dealId, Integer revisionId);


}
