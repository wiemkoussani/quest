package com.africinvest.erp.views;

import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(InvestmentTypeParameter.class)
public interface InvestmentTypeParameterView {

  boolean isActive();

  @IdMapping
  Long getId();

  ParameterTypeEnum getType();

  String getValue();

  Integer getSortRank();

  boolean isDefaultValue();

  DealTypeEnum getInvestmentType();
}
