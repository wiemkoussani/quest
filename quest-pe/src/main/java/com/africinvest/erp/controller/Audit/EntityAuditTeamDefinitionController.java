package com.africinvest.erp.controller.Audit;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.Audit.IEntityAuditTeamDefinitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/entities/revisions/team-definition")
public class EntityAuditTeamDefinitionController {
  private final IEntityAuditTeamDefinitionService entityAuditTeamDefinitionService;


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<RevisionDto>> getTeamDefinitionRevisionsPageOfEntity(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    ResultListWrapper<RevisionDto> result = entityAuditTeamDefinitionService.getFundTeamRevisionsPage(
        page, itemPerPage);
    return new ResponseEntity<>(result, HttpStatus.OK);

  }

  @GetMapping(value = "/workflow/{customWorkflowId}/page")
  public ResponseEntity<ResultListWrapper<RevisionDto>> getWorkflowTeamDefinitionRevisionsPageOfEntity(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @PathVariable Long customWorkflowId) {

    ResultListWrapper<RevisionDto> result = entityAuditTeamDefinitionService.getWorkflowTeamRevisionsPage(
        customWorkflowId,
        page, itemPerPage);
    return new ResponseEntity<>(result, HttpStatus.OK);

  }
}
