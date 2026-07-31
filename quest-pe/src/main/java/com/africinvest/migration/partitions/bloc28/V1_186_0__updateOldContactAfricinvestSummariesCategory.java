package com.africinvest.migration.partitions.bloc28;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_186_0__updateOldContactAfricinvestSummariesCategory extends BaseJavaMigration {

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<AfricinvestEntitySummary> contactsSummaries = africinvestEntitySummaryRepository.findByType(AfricinvestEntityEnumType.CONTACT);

    contactsSummaries.forEach(contactsSummary -> contactsSummary.setCategory(AfricinvestEntityCategoryEnum.OTHER));
  }
}
