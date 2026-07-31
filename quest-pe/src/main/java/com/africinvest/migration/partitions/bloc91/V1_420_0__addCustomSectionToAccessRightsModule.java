package com.africinvest.migration.partitions.bloc91;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_420_0__addCustomSectionToAccessRightsModule extends BaseJavaMigration {

  private final AccessRightsSectionRepository accessRightsSectionRepository = SpringUtility.getBean(
      AccessRightsSectionRepository.class);

  private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(
      CustomSectionRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<CustomSection> customSections = customSectionRepository.findByIsDynamicSection(true);

    List<AccessRightsSection> subModules = customSections.stream()
        .map(this::getAccessRightsSubModuleFromCustomSection)
        .filter(subModule -> subModule != null)
        .collect(Collectors.toList());

    accessRightsSectionRepository.saveAll(subModules);


  }

  public AccessRightsSection getAccessRightsSubModuleFromCustomSection(CustomSection customSection) {

    if (customSection.getCustomFormModule() == null ||
        customSection.getCustomFormModule().getModuleName() == null ||
        customSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum() == null) {
      return null;
    }

    AccessRightsModuleEnum accessRightsModuleEnum = customSection.getCustomFormModule().getModuleName().getAccessRightsModuleEnum();
    String subModuleName = customSection.getSectionName();

    boolean exists = accessRightsSectionRepository
        .findByModuleAndSectionName(accessRightsModuleEnum, subModuleName)
        .isPresent();
    if (exists) {
      return null;
    }

    AccessRightsSection subModule = new AccessRightsSection(accessRightsModuleEnum, subModuleName, true,
        customSection.getSectionOrder());

    return subModule;

  }
}
