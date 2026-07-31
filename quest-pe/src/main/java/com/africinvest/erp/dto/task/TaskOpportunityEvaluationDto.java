package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.deal.DealDetailsDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskOpportunityEvaluationDto extends TaskDto {

  private DealDetailsDto dealDetails;

  private String sourceName;

  private List<StatusHistoryDto> taskOpportunityDefinitionStatusHistories;

}
