package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class InvestorMainModelDTO {
    private String name;
    private String about;
    private String website;
    private String status;
    private String investorType;
    private String investorCategory;
    private Long aum;
    private String otherFundExposure;
    private String establishmentDate;
    private Boolean africaInvestor;
    private Boolean activePeInvestor;
    private Boolean activeVcInvestor;
    private Boolean activeDebtInvestorProvider;
    private Boolean impactInvestor;
    private List<String> countries;
    private List<String> investorOwners;
    private List<String> placementAgent;
    private InvestorAddressModelDTO address;
    private List<OptionModelDTO> investorCategories;
    private List<OptionModelDTO> regions ;
}
