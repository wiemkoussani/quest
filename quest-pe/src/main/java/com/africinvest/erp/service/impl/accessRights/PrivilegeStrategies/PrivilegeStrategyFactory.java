package com.africinvest.erp.service.impl.accessRights.PrivilegeStrategies;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.accessRights.IPrivilegeService;
import com.africinvest.erp.service.accessRights.ISharingRuleService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.impl.accessRights.IAccessRightsUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class PrivilegeStrategyFactory {

  private final IAccessRightsUtils accessRightsUtils;
  private final DealRepository dealRepository;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final ITeamMapService teamMapService;
  private final IPrivilegeService privilegeService;
  private final SessionBean sessionBean;
  private final ISharingRuleService sharingRuleService;


  public PrivilegeStrategy getPrivilegeStrategy(AccessRightsModuleEnum module) {
    switch (module) {
      case PIPELINE:
        return new PipelinePrivilegeStrategy(accessRightsUtils, teamMapService, dealRepository, privilegeService, sessionBean,
            sharingRuleService);
      case FUND:
        return new FundPrivilegeStrategy(accessRightsUtils, teamMapService, privilegeService, sessionBean, sharingRuleService);
      case COMMITTEE:
        return new CommitteePrivilegeStrategy(accessRightsUtils, committeeMeetingRepository, privilegeService, teamMapService, sessionBean,
            sharingRuleService);
      default:
        return new DefaultPrivilegeStrategy(accessRightsUtils, privilegeService, teamMapService, sessionBean, sharingRuleService);
    }
  }

  public PrivilegeStrategy getPrivilegeStrategy(String module) {
    switch (module) {
      case "DEAL":
        return new PipelinePrivilegeStrategy(accessRightsUtils, teamMapService, dealRepository, privilegeService, sessionBean,
            sharingRuleService);
      case "FUND":
        return new FundPrivilegeStrategy(accessRightsUtils, teamMapService, privilegeService, sessionBean, sharingRuleService);
      case "COMMITTEE":
        return new CommitteePrivilegeStrategy(accessRightsUtils, committeeMeetingRepository, privilegeService, teamMapService, sessionBean,
            sharingRuleService);
      default:
        return new DefaultPrivilegeStrategy(accessRightsUtils, privilegeService, teamMapService, sessionBean, sharingRuleService);
    }
  }


}
