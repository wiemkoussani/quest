package com.africinvest.migration.partitions.bloc43;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_246_0__updateMandatoryFieldsEnumForSectorGicsInEnvironmentOverviewFields extends BaseJavaMigration {

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private IQuestConfigService questConfigService = SpringUtility.getBean(
      IQuestConfigService.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (!(questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES) || client.equals("iandp"))) {
      List<EnvironmentOverviewFields> environmentOverviewFieldsList = environmentOverviewFieldsRepository.findEnvironmentOverviewFieldsByLabelAndMandatoryFieldsEnum(
          "Sector (GICS)", MandatoryFieldsEnum.AboutCompany_dropDownSectors);
      if (!environmentOverviewFieldsList.isEmpty()) {
        environmentOverviewFieldsList.forEach(
            environmentOverviewFields -> environmentOverviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_treeSectors));
      }
    }
  }
}
