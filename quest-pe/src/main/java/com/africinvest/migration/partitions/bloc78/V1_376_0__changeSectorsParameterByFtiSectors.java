package com.africinvest.migration.partitions.bloc78;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.repository.parameter.GroupIndustryRepository;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.impl.grantmanagement.flyway.ImportGrantSector;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_376_0__changeSectorsParameterByFtiSectors extends BaseJavaMigration {

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  private final SectorRepository sectorRepository = SpringUtility.getBean(
      SectorRepository.class);

  private final GroupIndustryRepository groupIndustryRepository = SpringUtility.getBean(
      GroupIndustryRepository.class);

  private ImportGrantSector importGrantSector = SpringUtility.getBean(
      ImportGrantSector.class);

  private IQuestConfigService questConfigService = SpringUtility.getBean(
      IQuestConfigService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES)) {

      this.importGrantSector.disableAllExistingPrimaryAndSecondarySectorsParameters();
      this.importGrantSector.removeAllExistingCompaniesRelatedPrimaryAndSecondarySectors();

      Map<String, Sector> sectorsMap = this.importGrantSector.getSectorsMapFromSheet();
      Map<String, List<GroupIndustry>> groupIndustryMap = this.importGrantSector.getActivitiesMapFromSheet();

      for (Map.Entry<String, List<GroupIndustry>> entry : groupIndustryMap.entrySet()) {
        String key = entry.getKey();
        List<GroupIndustry> groupIndustries = entry.getValue();

        if (sectorsMap.containsKey(key)) {
          Sector sector = sectorsMap.get(key);

          if (sector.getGroupIdustries() == null) {
            sector.setGroupIdustries(new ArrayList<>());
          }
          sector.getGroupIdustries().addAll(groupIndustries);

          groupIndustries.forEach(groupIndustry -> {
            groupIndustry.setSector(sector);
          });
          groupIndustryRepository.saveAll(groupIndustries);
        }
      }
      List<Sector> sectorsToSave = new ArrayList<>(sectorsMap.values());
      sectorRepository.saveAll(sectorsToSave);
    }
  }
}
