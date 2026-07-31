package com.africinvest.erp.service.Audit;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;

public interface IEntityAuditTeamDefinitionService {

  ResultListWrapper<RevisionDto> getFundTeamRevisionsPage(int page,
                                                          int itemPerPage);


  ResultListWrapper<RevisionDto> getWorkflowTeamRevisionsPage(Long customWorkflowId, int page,
                                                              int itemPerPage);
}
