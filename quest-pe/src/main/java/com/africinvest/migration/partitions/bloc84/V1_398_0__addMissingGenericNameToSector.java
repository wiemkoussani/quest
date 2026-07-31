package com.africinvest.migration.partitions.bloc84;

import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_398_0__addMissingGenericNameToSector extends BaseJavaMigration {


  private final SectorRepository sectorRepository = SpringUtility.getBean(
      SectorRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Sector> sectors = sectorRepository.findAll();
    sectors.forEach(sector -> {
      if (sector.getGenericName() == null || sector.getGenericName() != null && !sector.getGenericName().equals(sector.getName())) {
        sector.setGenericName(sector.getName());
      }
    });
    sectorRepository.saveAll(sectors);
  }


}