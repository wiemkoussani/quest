package com.africinvest.migration.partitions.bloc17;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_144_0__fixNullReferenceOfSummaryToEntity extends BaseJavaMigration {

  private final AfricinvestEntitySummaryRepository summaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);
  private final AfricinvestEntityRepository entityRepository =
      SpringUtility.getBean(AfricinvestEntityRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<AfricinvestEntitySummary> summariesWithNullEntity = summaryRepository
        .findByAfricinvestEntityNull();

    if (summariesWithNullEntity.size() == 0) {
      return;
    }

    Map<Long, AfricinvestEntity> entitiesIdsMap = entityRepository
        .findAll()
        .stream()
        .collect(Collectors.toMap(AfricinvestEntity::getId, Function.identity()));

    for (AfricinvestEntitySummary summary : summariesWithNullEntity) {
      //check if the summary has a corresponding entity before setting it
      if (entitiesIdsMap.get(summary.getId()) != null) {
        summary.setAfricinvestEntity(entitiesIdsMap.get(summary.getId()));
      }
    }

  }

}
