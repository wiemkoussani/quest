package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Parameter.class)
public interface ParameterView {

  boolean isActive();

  @IdMapping
  Long getId();

  ParameterTypeEnum getType();

  String getValue();

  Integer getSortRank();

  boolean isDefaultValue();
}