package com.africinvest.migration.partitions.bloc80;

import com.africinvest.erp.domain.formBuilder.FieldOption;
import com.africinvest.erp.repository.formBuilder.FieldOptionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_380_0__UpdateFrenchOptionNameColumnForFieldOptionTable extends BaseJavaMigration {
  private final FieldOptionRepository fieldOptionRepository = SpringUtility.getBean(
      FieldOptionRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<FieldOption> options = fieldOptionRepository.findAll();
    options.forEach(option -> option.setFrenchOptionName(option.getFrenchOptionName() != null ? option.getFrenchOptionName() : option.getOptionName()));
  }
}
