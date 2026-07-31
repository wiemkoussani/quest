package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskOpportunityDto {
  private DealDetailsDto dealDetails;

  private CompanyDetailsDto companyDetails;

  private Long taskId;

  private List<TeamMemberInstanceDto> teamMemberInstanceList;

  private CustomWorkflowDto selectedWorkflow;
}
