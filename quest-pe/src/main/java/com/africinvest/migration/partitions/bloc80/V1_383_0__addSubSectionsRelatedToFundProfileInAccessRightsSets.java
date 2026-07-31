package com.africinvest.migration.partitions.bloc80;

import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Set;

public class V1_383_0__addSubSectionsRelatedToFundProfileInAccessRightsSets extends BaseJavaMigration {

  private final PrivilegeRepository privilegeRepository = SpringUtility.getBean(
      PrivilegeRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Privilege> privileges = privilegeRepository.findAll();
    Set<AccessRightsStaticSectionEnum> accessRightsStaticSections = Set.of(
        AccessRightsStaticSectionEnum.FUND_TEAM,
        AccessRightsStaticSectionEnum.FUND_INVESTORS,
        AccessRightsStaticSectionEnum.FUND_VALUATION,
        AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT,
        AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES,
        AccessRightsStaticSectionEnum.FUND_DOCUMENTS,
        AccessRightsStaticSectionEnum.FUND_ACCESS_RIGHTS
    );
    privileges.forEach(privilege -> {
      if (privilege.getEditSet().contains(AccessRightsStaticSectionEnum.FUND_PROFILE)) {
        privilege.getEditSet().addAll(accessRightsStaticSections);
      }
      if (privilege.getViewSet().contains(AccessRightsStaticSectionEnum.FUND_PROFILE)) {
        privilege.getViewSet().addAll(accessRightsStaticSections);
      }
    });
  }
}
