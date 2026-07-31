package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.Industry;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.List;

@EntityView(Industry.class)
public interface IndustryView {

  @IdMapping
  Long getId();

  String getGenericName();

  boolean isActive();

  String getName();

  Integer getSortRank();

  List<SubIndustryView> getSubIdustries();
}