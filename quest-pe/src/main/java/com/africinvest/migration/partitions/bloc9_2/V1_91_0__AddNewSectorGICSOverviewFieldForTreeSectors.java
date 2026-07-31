package com.africinvest.migration.partitions.bloc9_2;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_91_0__AddNewSectorGICSOverviewFieldForTreeSectors extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    OverviewFields treeSectorGics = overviewFieldsRepository.findByLabel("Sector (GICS)");
    treeSectorGics.setVisibilityKey("aboutTheCompany.treeSectors");
    overviewFieldsRepository.save(treeSectorGics);

    OverviewFields sectorGics = new OverviewFields();
    sectorGics.setLabel("Sector");
    sectorGics.setLabelKey(treeSectorGics.getLabelKey());
    sectorGics.setMandatoryFieldsEnum(treeSectorGics.getMandatoryFieldsEnum());
    sectorGics.setRelatedFieldSetEnum(treeSectorGics.getRelatedFieldSetEnum());
    sectorGics.setRelatedEntityEnum(treeSectorGics.getRelatedEntityEnum());
    sectorGics.setOverviewFieldType(OverviewFieldTypeEnum.ALL);
    sectorGics.setVisibilityKey("dealCompanyDashboard.dropDownSector");
    sectorGics.setLastModification(new Date());
    overviewFieldsRepository.save(sectorGics);
  }

}
