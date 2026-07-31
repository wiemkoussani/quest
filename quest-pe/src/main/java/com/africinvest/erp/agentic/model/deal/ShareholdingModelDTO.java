package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.shareholding.ShareholdingStatsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ShareholdingModelDTO {

    private ShareholdingStatsModelDTO stats;
    private List<ShareholderModelDTO> shareholders;
}