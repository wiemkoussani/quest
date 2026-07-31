package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import java.util.List;

public interface IDealDynamicLinkService {

  void saveUserDynamicLinks(List<TeamMemberInstance> teamMemberInstanceList);
}
