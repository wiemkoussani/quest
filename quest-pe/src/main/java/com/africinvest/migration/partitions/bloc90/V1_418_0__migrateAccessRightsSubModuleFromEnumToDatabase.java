package com.africinvest.migration.partitions.bloc90;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_418_0__migrateAccessRightsSubModuleFromEnumToDatabase extends BaseJavaMigration {

  private final AccessRightsSectionRepository accessRightsSectionRepository = SpringUtility.getBean(
      AccessRightsSectionRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<AccessRightsSection> newAccessRightsSectionRepositories = new ArrayList<>();

    List<AccessRightsSection> existingAccessRightsSectionRepositories = accessRightsSectionRepository.findAll();

    for (AccessRightsStaticSectionEnum section : AccessRightsStaticSectionEnum.values()) {
      AccessRightsModuleEnum newModuleEnum = section.getAccessRightsModuleEnum();

      boolean exists = existingAccessRightsSectionRepositories.stream()
          .anyMatch(existingModule -> existingModule.getModule().equals(newModuleEnum) && existingModule.getSectionName()
              .equals(section.toString()));

      if (newModuleEnum != null && !exists) {
        AccessRightsSection subModule = new AccessRightsSection(newModuleEnum, section.toString(), false,
            section.getSortRank());
        newAccessRightsSectionRepositories.add(subModule);
      }
    }
    if (newAccessRightsSectionRepositories.size() > 0) {
      accessRightsSectionRepository.saveAll(newAccessRightsSectionRepositories);
    }

  }


}
