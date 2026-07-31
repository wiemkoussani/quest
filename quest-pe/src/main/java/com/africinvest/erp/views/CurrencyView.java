package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.Currency;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Currency.class)
public interface CurrencyView {

  boolean isActive();

  @IdMapping
  Long getId();

  String getName();

  boolean isReference();

  boolean isDefaultCurrency();

  Integer getSortRank();
}
