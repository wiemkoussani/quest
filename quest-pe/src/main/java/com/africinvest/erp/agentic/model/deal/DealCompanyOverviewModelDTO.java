package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DealCompanyOverviewModelDTO {

    private String dealStatus;
    private String investmentType;
    private String country;
    private String status;
    private String fund;
    private List<String> cofunds;
    private List<StakeholderModelDTO> stakeholders;
}