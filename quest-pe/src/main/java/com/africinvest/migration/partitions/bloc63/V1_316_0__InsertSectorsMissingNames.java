package com.africinvest.migration.partitions.bloc63;

import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import java.util.List;

public class V1_316_0__InsertSectorsMissingNames extends BaseJavaMigration {

    private final SectorRepository sectorRepository = SpringUtility.getBean(SectorRepository.class);

    @Override
    public void migrate(Context context) throws Exception {
        List<Sector> sectors = sectorRepository.findByActiveTrueOrderBySortRankAsc();

        sectors.forEach(sector -> {
            if (sector.getName() == null) {
                sector.setName(sector.getGenericName());
            }
        });
    }
}
