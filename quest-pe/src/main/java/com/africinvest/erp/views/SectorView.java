package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.Sector;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.List;

@EntityView(Sector.class)
public interface SectorView extends GICSView {

  @IdMapping
  Long getId();

  String getGenericName();

  boolean isActive();

  List<GroupIndustryView> getGroupIdustries();

  String getName();

  Integer getSortRank();
}