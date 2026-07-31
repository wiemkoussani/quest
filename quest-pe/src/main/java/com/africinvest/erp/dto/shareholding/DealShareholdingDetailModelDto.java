package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DealShareholdingDetailModelDto {
    private DealDetailsModelDTO deal;
    private Map<String, Object> shareholding;
}
