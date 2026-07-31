package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
public class DealExceptionalProcessDetailModelDto {
    DealDetailsModelDTO dealDetails ;
    List<ProcessInstanceSummaryDto> exceptionalProcess ;
}
