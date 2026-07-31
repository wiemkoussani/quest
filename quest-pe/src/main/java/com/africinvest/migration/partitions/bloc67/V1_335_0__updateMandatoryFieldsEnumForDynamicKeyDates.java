package com.africinvest.migration.partitions.bloc67;

import com.africinvest.erp.domain.parameter.ConfigurableOverviewFields;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.ConfigurableOverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_335_0__updateMandatoryFieldsEnumForDynamicKeyDates extends BaseJavaMigration {

  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository = SpringUtility.getBean(
      ConfigurableOverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<ConfigurableOverviewFields> configurableOverviewFieldsList = configurableOverviewFieldsRepository.findByType(ConfigurableOverviewFieldsEnum.KEY_DATE);
    configurableOverviewFieldsList.forEach(configurableOverviewField -> configurableOverviewField.getField().setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES));
  }
}
