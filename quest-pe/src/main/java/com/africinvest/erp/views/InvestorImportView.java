package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ExtraDetails;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Investor.class)
public interface InvestorImportView {

  @IdMapping
  Long getId();

  AfricinvestEntitySummaryView getInvestorEntity();


  @EntityView(AfricinvestEntitySummary.class)
  public interface AfricinvestEntitySummaryView {

    @IdMapping
    Long getId();

    String getName();

  }
}