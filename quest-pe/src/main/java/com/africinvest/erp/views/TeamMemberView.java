package com.africinvest.erp.views;

import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.enumerations.TeamMemberType;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.List;

@EntityView(TeamMember.class)
public interface TeamMemberView {

  @IdMapping
  Long getId();

  String getLabel();

  TeamMemberType getType();

  Boolean isBoardMember();

  Boolean isInvestmentTeamMember();

  List<ParameterView> getPositions();
}