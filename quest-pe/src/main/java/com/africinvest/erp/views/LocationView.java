package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.Location;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;

@EntityView(Location.class)
public interface LocationView {

  @IdMapping
  Long getId();

  @Mapping("genericName")
  String getGenericName();

  @Mapping("TREAT(this AS Country ).name")
  String getName();


}