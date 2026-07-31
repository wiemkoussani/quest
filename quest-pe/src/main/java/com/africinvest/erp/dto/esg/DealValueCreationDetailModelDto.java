package com.africinvest.erp.dto.esg;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class DealValueCreationDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<ESGActionPlanDto> valuCreationPlans;
}
