package com.africinvest.erp.dto.ai;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@NoArgsConstructor
@AllArgsConstructor

@Setter
@Getter
public class AiInsightDetailModelDTO {
    DealDetailsModelDTO DealDetails ;
    private String analysisContent;


}
