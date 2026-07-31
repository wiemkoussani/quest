package com.africinvest.erp.views;

import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(InvestmentEntity.class)
public interface InvestmentEntityView {

  @IdMapping
  Long getId();

  FundView getInvestmentEntity();

  Double getInvestmentSize();

  @EntityView(Fund.class)
  public interface FundView {

    @IdMapping
    Long getId();

    String getName();

    String getShortName();
  }
}