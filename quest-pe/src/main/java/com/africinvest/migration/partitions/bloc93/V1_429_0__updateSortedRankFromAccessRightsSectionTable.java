package com.africinvest.migration.partitions.bloc93;

import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_429_0__updateSortedRankFromAccessRightsSectionTable extends BaseJavaMigration {

  private final IAccessRightsDefaultService accessRightsDefaultService = SpringUtility.getBean(
      IAccessRightsDefaultService.class);

  private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(
      CustomSectionRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    List<CustomSection> customSections = customSectionRepository.findAll();

    customSections.forEach(accessRightsDefaultService::updateCustomSectionOrder);

  }


}
