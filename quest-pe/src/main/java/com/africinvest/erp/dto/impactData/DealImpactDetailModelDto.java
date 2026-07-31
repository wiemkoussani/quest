package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DealImpactDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<ImpactDataDto> impacts;
}