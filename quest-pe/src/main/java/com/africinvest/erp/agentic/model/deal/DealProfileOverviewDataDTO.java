package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DealProfileOverviewDataDTO {

    private DealCompanyOverviewModelDTO overview;
    private OverviewCompanyProfileModelDTO companyProfile;
}