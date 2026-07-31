package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class RelatedDealModelDTO {
    private String companyName;
    private String fund;
    private String dealStatus;
    private Double totalDealSize;
    private String investmentType;
    private String country;
}
