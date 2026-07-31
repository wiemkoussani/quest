package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.GICSParticipation;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(GICSParticipation.class)
public interface GICSParticipationView {

  @IdMapping
  Long getId();

  float getPercent();

  GICSView getSector();
}
