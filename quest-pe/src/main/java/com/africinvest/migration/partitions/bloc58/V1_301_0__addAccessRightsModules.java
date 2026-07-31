package com.africinvest.migration.partitions.bloc58;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.formBuilder.CustomFormModule;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormModuleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_301_0__addAccessRightsModules extends BaseJavaMigration {

  private final ModuleRepository moduleRepository = SpringUtility.getBean(ModuleRepository.class);
  private final PrivilegeRepository privilegeRepository = SpringUtility.getBean(PrivilegeRepository.class);
  private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
  private final AccessRightsSectionRepository accessRightsSectionRepository = SpringUtility.getBean(AccessRightsSectionRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    for (AccessRightsModuleEnum module : AccessRightsModuleEnum.values()) {
      if (moduleRepository.findModuleByName(module) == null) {
        Module newModule = new Module();
        newModule.setName(module);
        newModule.setOwnerPrivilege(createFullPrivilege(module, 4L));
        newModule.setFundTeamPrivilege(createFullPrivilege(module, 4L));
        newModule.setDealTeamPrivilege(createFullPrivilege(module, 4L));
        newModule.setPublicPrivilege(createFullPrivilege(module, 4L));
        moduleRepository.save(newModule);
      }
    }
  }

  public Privilege createFullPrivilege(AccessRightsModuleEnum module, Long level) {
    Privilege privilege = new Privilege();

    privilege.setLevel(level);

    Set<AccessRightsSection> sectionSet = getAccessRightsSectionByModule(module);
    privilege.setViewSections(sectionSet);
    privilege.setEditSections(sectionSet);

    return privilegeRepository.save(privilege);
  }

  public Set<AccessRightsSection> getAccessRightsSectionByModule(AccessRightsModuleEnum module) {
    Set<AccessRightsSection> sections = new HashSet<>();
    sections.addAll(getStaticSection(module));
    sections.addAll(getDynamicSections(module));
    return sections;
  }

  public Set<AccessRightsSection> getStaticSection(AccessRightsModuleEnum module) {
    Set<AccessRightsSection> result = new HashSet<>();

    Set<AccessRightsStaticSectionEnum> sectionsEnum = Arrays.stream(AccessRightsStaticSectionEnum.values())
        .filter(section -> section.getAccessRightsModuleEnum().equals(module)).collect(Collectors.toSet());

    for (AccessRightsStaticSectionEnum sectionEnum : sectionsEnum) {
      Optional<AccessRightsSection> section = accessRightsSectionRepository.findByModuleAndSectionName(module, sectionEnum.name());

      if (section.isPresent()) {
        result.add(section.get());
      } else {
        AccessRightsSection newSection = new AccessRightsSection();
        newSection.setModule(module);
        newSection.setSectionName(sectionEnum.name());
        newSection.setRankOrder(sectionEnum.getSortRank());
        newSection.setDynamicSection(false);
        newSection = accessRightsSectionRepository.save(newSection);
        result.add(newSection);
      }
    }
    return result;

  }

  public Set<AccessRightsSection> getDynamicSections(AccessRightsModuleEnum module) {
    Set<AccessRightsSection> result = new HashSet<>();

    Set<CustomFormModulesEnum> customFormModulesEnums = Arrays.stream(CustomFormModulesEnum.values())
        .filter(customFormModulesEnum -> customFormModulesEnum != null && customFormModulesEnum.getAccessRightsModuleEnum() != null
            && customFormModulesEnum.getAccessRightsModuleEnum().equals(module))
        .collect(Collectors.toSet());
    customFormModulesEnums.forEach(customFormModulesEnum -> {
      CustomFormModule customFormModule = customFormModuleRepository.findByModuleName(customFormModulesEnum);
      if (customFormModule != null) {
        List<CustomSection> customSections = customFormModule.getCustomSections();
        for (CustomSection customSection : customSections) {
          Optional<AccessRightsSection> section = accessRightsSectionRepository.findByModuleAndSectionName(module,
              customSection.getSectionName());
          if (section.isPresent()) {
            result.add(section.get());
          } else {
            AccessRightsSection newSection = new AccessRightsSection();
            newSection.setModule(module);
            newSection.setSectionName(customSection.getSectionName());
            newSection.setRankOrder(customSection.getSectionOrder());
            newSection.setDynamicSection(true);
            newSection = accessRightsSectionRepository.save(newSection);
            result.add(newSection);
          }
        }
      }

    });

    return result;
  }


}