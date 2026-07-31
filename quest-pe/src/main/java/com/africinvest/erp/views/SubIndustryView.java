package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.SubIndustry;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(SubIndustry.class)
public interface SubIndustryView {

  @IdMapping
  Long getId();

  String getGenericName();

  boolean isActive();

  String getName();

  Integer getSortRank();
}