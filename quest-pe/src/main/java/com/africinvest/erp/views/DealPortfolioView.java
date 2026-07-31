package com.africinvest.erp.views;

import com.africinvest.erp.domain.deal.Deal;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.Date;
import java.util.List;

@EntityView(Deal.class)
public interface DealPortfolioView {

  DealCompanyView getCompany();

  Date getCreationDate();

  Boolean isConfidential();

  CurrencyView getCurrency();

  @IdMapping
  Long getId();

  InvestmentTypeParameterView getInvestmentTypeParameter();

  ParameterView getSubStatus();

  String getSoughtTransaction();

  DynamicLifeCycleView getDynamicLifeCycle();

  String getSourceName();

  ParameterView getSourceType();

  OrderedParameterView getHotDeal();

  InvestmentEntityView getFirstInvestment();

  List<InvestmentEntityView> getCoInvestments();


}