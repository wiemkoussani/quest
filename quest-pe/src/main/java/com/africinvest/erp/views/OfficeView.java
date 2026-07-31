package com.africinvest.erp.views;

import com.africinvest.erp.domain.parameter.Office;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.List;

@EntityView(Office.class)
public interface OfficeView {

  boolean isActive();

  @IdMapping
  Long getId();

  String getOfficeName();

  Integer getSortRank();

  List<TeamMemberInstanceView> getDefaultTeamMembers();
}