package com.africinvest.erp.views;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.EntityViewInheritance;
import com.blazebit.persistence.view.IdMapping;


@EntityView(CompanyOpportunity.class)
@EntityViewInheritance
public interface CompanyOpportunityView {

    @IdMapping
    Long getId();



}