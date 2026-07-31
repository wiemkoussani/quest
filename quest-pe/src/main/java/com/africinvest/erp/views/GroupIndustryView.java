package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.List;

@EntityView(GroupIndustry.class)
public interface GroupIndustryView {

  @IdMapping
  Long getId();

  String getGenericName();

  boolean isActive();

  List<IndustryView> getIndustries();

  String getName();

  Integer getSortRank();
}