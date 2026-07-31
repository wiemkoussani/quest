package com.africinvest.migration.partitions.bloc7_4;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_81_0__updateAnticipatedOwnershipOverviewField extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields anticipatedOwnerShip = overviewFieldsRepository.findByLabel(
        "Anticipated ownership(%)");
    anticipatedOwnerShip.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_anticipatedOwnership);
    anticipatedOwnerShip.setOverviewFieldType(OverviewFieldTypeEnum.ALL);
    anticipatedOwnerShip.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
    anticipatedOwnerShip.setVisibilityKey("dealCompanyDashboard.anticipatedOwnership");
    overviewFieldsRepository.save(anticipatedOwnerShip);
  }

}
