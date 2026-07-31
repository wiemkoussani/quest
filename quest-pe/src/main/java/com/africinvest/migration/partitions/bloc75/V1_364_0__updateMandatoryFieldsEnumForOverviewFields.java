package com.africinvest.migration.partitions.bloc75;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_364_0__updateMandatoryFieldsEnumForOverviewFields extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<OverviewFields> overviewFields = overviewFieldsRepository.findAllByMandatoryFieldsEnum(MandatoryFieldsEnum.Custom_Other_Deal_Info);
    overviewFields.forEach(overviewFields1 -> overviewFields1.setMandatoryFieldsEnum(MandatoryFieldsEnum.Custom_DealOverviews));

    List<EnvironmentOverviewFields> environmentOverviewFields = environmentOverviewFieldsRepository.findAllByMandatoryFieldsEnum(MandatoryFieldsEnum.Custom_Other_Deal_Info);
    environmentOverviewFields.forEach(environmentOverviewFields1 -> environmentOverviewFields1.setMandatoryFieldsEnum(MandatoryFieldsEnum.Custom_DealOverviews));
  }
}
