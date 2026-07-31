package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.GICS;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.EntityViewInheritance;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;

@EntityView(GICS.class)
@EntityViewInheritance
public interface GICSView {

  @IdMapping
  Long getId();

  String getGenericName();

  @Mapping("CASE " + "WHEN TYPE(this) = Sector THEN TREAT(this AS Sector).name "
      + "WHEN TYPE(this) = GroupIndustry THEN TREAT(this AS GroupIndustry).name "
      + "WHEN TYPE(this) = Industry THEN TREAT(this AS Industry).name "
      + "WHEN TYPE(this) = SubIndustry THEN TREAT(this AS SubIndustry).name " + "ELSE null END")
  String getName();


}
