package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class OverviewMainTermsModelDTO {

    private String businessDescription;
    private String soughtTransaction;
    private String descriptionApprovedTransaction;
    private String useOfFunds;
    private String investmentThesis;
    private String impactThesis;
    private String sourcingContext;
    private String identifiedRisk;
    private String shareholdingText;
    private String kpis;
    private String keyStakeholders;
    private String officersAndDirectorsInfo;
    private String shareholdersAgr;
    private String loanAgr;
    private List<MainTermModelDTO> mainTerms;
}