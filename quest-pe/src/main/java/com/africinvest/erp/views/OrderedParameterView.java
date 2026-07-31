package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(OrderedParameter.class)
public interface OrderedParameterView {

  boolean isActive();

  @IdMapping
  Long getId();

  ParameterTypeEnum getType();

  String getValue();

  Integer getSortRank();

  boolean isDefaultValue();

  int getRank();
}