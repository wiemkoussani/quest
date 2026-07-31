package com.africinvest.migration.partitions.bloc16;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_142_0__checkEntitiesWithoutSummariesAndCreateThem extends BaseJavaMigration {

  private final AfricinvestEntityRepository entityRepository =
      SpringUtility.getBean(AfricinvestEntityRepository.class);
  private final AfricinvestEntitySummaryRepository summaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);
  private final AfricinvestEntityMapper africinvestEntityMapper =
      SpringUtility.getBean(AfricinvestEntityMapper.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<AfricinvestEntity> allEntities = entityRepository.findAll();
    List<Long> allSummaries = summaryRepository.getAllSummariesIds();

    List<AfricinvestEntitySummary> summariesToAdd = new ArrayList<>();
    AfricinvestEntityDto entityDto;

    for (AfricinvestEntity entity : allEntities) {
      if (!allSummaries.contains(entity.getId())) {
        entityDto = africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(entity);
        AfricinvestEntitySummary newSummary = new AfricinvestEntitySummary(
            entityDto.getId(),
            entityDto.getCategory(),
            entityDto.getName(),
            entityDto.getType(),
            entityDto.getSubType(),
            entity
        );
        summariesToAdd.add(newSummary);
      }
    }

    summaryRepository.saveAll(summariesToAdd);
  }

}
