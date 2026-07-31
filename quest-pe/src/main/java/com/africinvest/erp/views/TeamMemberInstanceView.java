package com.africinvest.erp.views;

import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(TeamMemberInstance.class)
public interface TeamMemberInstanceView {

  @IdMapping
  Long getId();

  AIUserDealView getConcreteUser();

  TeamMemberView getTeamMember();
}