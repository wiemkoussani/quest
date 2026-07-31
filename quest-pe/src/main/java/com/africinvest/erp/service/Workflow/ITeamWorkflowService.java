package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.dto.deal.DynamicDealTeamDto;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.exception.DealTeamNotFoundException;
import com.africinvest.erp.exception.ProcessEmptyAssigneesListException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ITeamWorkflowService {

  @Transactional
  List<TeamGroupDto> saveTeamDefinition(Long customWorkflowId, List<TeamGroupDto> teamGroupDtoList)
      throws ProcessEmptyAssigneesListException;

  TeamDefinitionDto getLastTeamDefinitionByCustomWorkflow(Long customWorkflowId);

  DynamicDealTeamDto updateDynamicDealTeam(DynamicDealTeamDto dynamicDealTeamDto)
      throws DealTeamNotFoundException;

  DynamicDealTeamDto getDynamicDealTeamByDeal(Long deal_id, Integer revisionId);
  List<TeamMemberModelDTO> getDynamicDealTeamModelByDeal(Long deal_id, Integer revisionId);


  List<TeamGroupDto> getTeamDefinitionByWorkflowDefinition(Long customWorkflowId);
}
