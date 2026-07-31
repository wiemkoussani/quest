package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class RelatedDealsModelDTO {
    private List<RelatedDealModelDTO> deals;
    private List<RelatedDealModelDTO> followOnDeals;
    private boolean inPortfolioCompany;
    private boolean enabledFollowOn;
}
