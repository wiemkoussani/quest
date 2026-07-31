package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.workflow.TeamMemberInstance;

import java.util.List;

public interface DynamicTeam {
    List<TeamMemberInstance> getTeamMembers();
}
