package com.africinvest.migration.partitions.bloc35;

import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.impl.grantmanagement.flyway.DatasFromExcelFile;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.migration.SpringUtility;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_209_0__insertRelatedFtiGrantParameters extends
    BaseJavaMigration {

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);
  private DatasFromExcelFile datasFromExcelFile = SpringUtility.getBean(
      DatasFromExcelFile.class);
  private IQuestConfigService questConfigService = SpringUtility.getBean(
      IQuestConfigService.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES)) {
      datasFromExcelFile.insertNationalitiesFromSheet();
      datasFromExcelFile.insertActivitiesFromSheet();
      datasFromExcelFile.insertSectorsFromSheet();
      datasFromExcelFile.insertPromoter();
      datasFromExcelFile.insertJuridicFormParameters();
      datasFromExcelFile.insertInvestementNatureFormParameters();
      Map<Integer, OtherGovernorate> map = datasFromExcelFile.insertOtherGovernorateFromSheet();
      datasFromExcelFile.insertDelegationFromSheet(map);
      datasFromExcelFile.setDelegationGroups();
      datasFromExcelFile.insertPrioritySectorsCategory();
      datasFromExcelFile.insertEconomicSectorsCategory();
      datasFromExcelFile.insertEconomicPerformanceCategory();
      datasFromExcelFile.insertEconomicPerformanceType();
      datasFromExcelFile.insertNationalInterest();
      datasFromExcelFile.insertDurableDevelopement();
      datasFromExcelFile.insertEconomicPerformanceProject();
      datasFromExcelFile.insertRegionalDevelopmentType();
    }
  }
}
