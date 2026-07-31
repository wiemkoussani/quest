package com.africinvest.migration.partitions.bloc91;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_419_0__migratePrivilegeToUseAccessRightsSubModule extends BaseJavaMigration {

  private final AccessRightsSectionRepository accessRightsSectionRepository = SpringUtility.getBean(
      AccessRightsSectionRepository.class);

  private final PrivilegeRepository privilegeRepository = SpringUtility.getBean(
      PrivilegeRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<AccessRightsSection> accessRightsSectionRepositories = accessRightsSectionRepository.findAll();
    List<Privilege> privileges = privilegeRepository.findAll();

    privileges.forEach(privilege -> {
      Set<AccessRightsStaticSectionEnum> viewSet = privilege.getViewSet();
      Set<AccessRightsStaticSectionEnum> editSet = privilege.getEditSet();

      List<String> viewSetNames = viewSet.stream().map(AccessRightsStaticSectionEnum::toString).collect(Collectors.toList());
      List<String> editSetNames = editSet.stream().map(AccessRightsStaticSectionEnum::toString).collect(Collectors.toList());

      Set<AccessRightsSection> subModuleViewSet = accessRightsSectionRepositories.stream()
          .filter(subModule -> viewSetNames.contains(subModule.getSectionName())).collect(Collectors.toSet());
      Set<AccessRightsSection> subModuleEditSet = accessRightsSectionRepositories.stream()
          .filter(subModule -> editSetNames.contains(subModule.getSectionName())).collect(Collectors.toSet());

      privilege.setViewSections(subModuleViewSet);
      privilege.setEditSections(subModuleEditSet);

    });
    privilegeRepository.saveAll(privileges);


  }

}
