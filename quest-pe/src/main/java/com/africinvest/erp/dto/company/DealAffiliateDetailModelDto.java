package com.africinvest.erp.dto.company;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DealAffiliateDetailModelDto {
    private DealDetailsModelDTO deal;
    private List<AffiliateModelDto> affiliates;
}
