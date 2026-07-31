package com.africinvest.migration.partitions.bloc64;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_322_0__DeleteDuplicatedPhoneOverviewField extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<OverviewFields> phoneOverviewFields = overviewFieldsRepository.findByLabelAndMandatoryFieldsEnum("Phone", MandatoryFieldsEnum.AboutCompany_phone);
    if (!phoneOverviewFields.isEmpty()) {
      List<OverviewFields> phoneOverviewFieldsToDelete = phoneOverviewFields.subList(1, phoneOverviewFields.size());
      overviewFieldsRepository.deleteAll(phoneOverviewFieldsToDelete);
    }
  }
}
