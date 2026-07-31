package com.africinvest.erp.service.Audit;

import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;

import java.security.Principal;
import java.util.List;


public interface IAuditService {

  ResultListWrapper<RevisionDto> getRevisionsPage(String entityName, Long id, int page,
      int itemPerPage);
  ResultListWrapper<RevisionModelDTO> getRevisionsPageByName(String entityName, Long id, int page,
                                                             int itemPerPage);

  ResultListWrapper<RevisionDto> getDeletedEntityPage(String entityName, int page, int itemPerPage);

  Object getRevision(String entityName, Long entityId, Integer revisionNumber) throws Exception;

  RevisionDto getDeletedEntity(String entityName, Long entityId) throws Exception;

  /***/
  List<ActivityDto> getEntityActivitiesAtSpecificRevision(Long entityId,
      Integer revisionId); //USED

  ResultListWrapper<AlertDto> getEntityAlertsAtSpecificRevision(Long entityId, Integer revisionId); //fine


  ResultListWrapper<LoanDto> getLoansPageAtSpecificRevision(Long fundId,
      Integer revisionNumber, int page, int itemPerPage);

  BasicDealDetailsDto getMainDealDetailsAtSpecificRevision(Long dealId, Integer revisionId,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException;

  List<ActivityFundRaisingDto> findFundRaisingActivitiesAtSpecificRevision(Long fundId,
      Integer revisionId);

  List<Activity> findActivitiesByExtParticipantsAtSpecificRevision(Long entityId,
      Integer revisionId);
}
