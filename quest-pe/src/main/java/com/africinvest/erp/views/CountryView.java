package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Country;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;

@EntityView(Country.class)
public interface CountryView extends LocationView {

  @IdMapping
  Long getId();

  String getName();

}