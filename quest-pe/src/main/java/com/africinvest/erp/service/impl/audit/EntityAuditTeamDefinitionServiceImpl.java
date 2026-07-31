package com.africinvest.erp.service.impl.audit;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.Audit.IEntityAuditTeamDefinitionService;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.audit.RevisionConversionUtils;
import com.africinvest.utils.audit.RevisionUtils;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityAuditTeamDefinitionServiceImpl implements IEntityAuditTeamDefinitionService {

  private final RevisionUtils revisionUtils;
  private final AuditUtils auditUtils;
  private final RevisionConversionUtils revisionConversionUtils;

  public ResultListWrapper<RevisionDto> getFundTeamRevisionsPage(int page,
      int itemPerPage) {

    List<Revision> revisions = auditUtils.getFundDefinitionsAtSpecificRevision(
        PageRequest.of(page - 1, itemPerPage));
    List<RevisionDto> revisionsList = revisions.stream()
        .map(r -> revisionConversionUtils.convertToRevision(r, "TeamDefinition")).collect(Collectors.toList());
    return new ResultListWrapper<>(
        Long.valueOf(revisions.size()), revisionsList);
  }

  public ResultListWrapper<RevisionDto> getWorkflowTeamRevisionsPage(Long customWorkflowId,
      int page,
      int itemPerPage) {

    List<Revision> revisions = auditUtils.getWorkflowDefinitionsAtSpecificRevision(customWorkflowId,
        PageRequest.of(page - 1, itemPerPage));
    List<RevisionDto> revisionsList = revisions.stream()
        .map(r -> revisionConversionUtils.convertToRevision(r, "TeamDefinition")).collect(Collectors.toList());
    return new ResultListWrapper<>(
        Long.valueOf(revisions.size()), revisionsList);
  }
}
