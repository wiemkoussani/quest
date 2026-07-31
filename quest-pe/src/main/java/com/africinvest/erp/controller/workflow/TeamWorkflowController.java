package com.africinvest.erp.controller.workflow;

import com.africinvest.erp.dto.deal.DynamicDealTeamDto;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.exception.DealTeamNotFoundException;
import com.africinvest.erp.exception.ProcessEmptyAssigneesListException;
import com.africinvest.erp.service.Workflow.ITeamWorkflowService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/workflows")
public class TeamWorkflowController {

  private final ITeamWorkflowService teamWorkflowService;


  @PostMapping(value = "/custom-workflow/{customWorkflowId}/teams")
  public ResponseEntity<List<TeamGroupDto>> saveTeamDefinition(@PathVariable Long customWorkflowId,
      @RequestBody List<TeamGroupDto> teamGroupsDto) throws ProcessEmptyAssigneesListException {
    ResponseEntity<List<TeamGroupDto>> teamGroupsRes = null;
    if (teamGroupsDto != null) {
      teamGroupsRes = new ResponseEntity<>(
          this.teamWorkflowService.saveTeamDefinition(customWorkflowId, teamGroupsDto),
          HttpStatus.ACCEPTED);
    }
    return teamGroupsRes;
  }

  @GetMapping(value = "/custom-workflows/{customWorkflowId}/team-definition")
  public ResponseEntity<TeamDefinitionDto> getTeamDefinitionByCustomWorkflowId(
      @PathVariable Long customWorkflowId) {
    return new ResponseEntity<>(
        this.teamWorkflowService.getLastTeamDefinitionByCustomWorkflow(customWorkflowId),
        HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/definition/{workflowDefinitionId}/teams")
  public ResponseEntity<List<TeamGroupDto>> getTeamDefinitionByWorkflowDefinition(
      @PathVariable Long workflowDefinitionId) {
    return new ResponseEntity<>(
        this.teamWorkflowService.getTeamDefinitionByWorkflowDefinition(workflowDefinitionId),
        HttpStatus.ACCEPTED);
  }

  @PostMapping(value = "/deals/dynamic-teams")
  public ResponseEntity<DynamicDealTeamDto> saveDynamicDealTeam(
      @RequestBody DynamicDealTeamDto dynamicDealTeamDto) {
    ResponseEntity<DynamicDealTeamDto> dynamicDealTeamDtoRes = null;
    try {
      if (dynamicDealTeamDto != null) {
        dynamicDealTeamDtoRes = new ResponseEntity<>(
            teamWorkflowService.updateDynamicDealTeam(dynamicDealTeamDto), HttpStatus.CREATED);
      }
      return dynamicDealTeamDtoRes;
    } catch (DealTeamNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping(value = "/deals/{dealId}/dynamic-teams")
  public ResponseEntity<DynamicDealTeamDto> getDynamicDealTeamByDeal(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        this.teamWorkflowService.getDynamicDealTeamByDeal(dealId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/deals/{dealId}/dynamic-teams/revision/{revisionId}")
  public ResponseEntity<DynamicDealTeamDto> getDynamicDealTeamByDealAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        this.teamWorkflowService.getDynamicDealTeamByDeal(dealId, revisionId),
        HttpStatus.OK);
  }
}
