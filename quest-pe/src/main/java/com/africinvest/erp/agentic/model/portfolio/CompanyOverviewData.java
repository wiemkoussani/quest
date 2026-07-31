package com.africinvest.erp.agentic.model.portfolio;

import com.africinvest.erp.dto.deal.DealCompanyOverviewDto;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;

public record CompanyOverviewData(
        DealCompanyOverviewDto companyOverview,
        OverviewCompanyProfileDto companyProfile
) {}