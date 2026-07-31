package com.africinvest.migration.partitions.bloc18;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_148_0__deleteDuplicatedRealizedFromConfiguration extends BaseJavaMigration {

  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
      CashflowFieldsRepository.class);

  private final CashflowParametersConfigurationRepository cashflowParametersConfigurationRepository = SpringUtility.getBean(
      CashflowParametersConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<CashflowFields> realizedFields = cashflowFieldsRepository.findByLabel("Realized");
    if (realizedFields.size() > 1) {
      realizedFields.subList(1, realizedFields.size()).forEach(field -> {
        cashflowParametersConfigurationRepository.deleteByAssociatedField(field);
        cashflowFieldsRepository.delete(field);
      });

    }

  }

}
