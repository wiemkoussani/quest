package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.UserEvaluationDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskOpportunityValidationDto extends TaskDto {

  private DealDetailsDto dealDetails;

  private List<UserEvaluationDto> evaluations;

  private String sourceName;

  private List<StatusHistoryDto> taskOpportunityDefinitionStatusHistories;
}

