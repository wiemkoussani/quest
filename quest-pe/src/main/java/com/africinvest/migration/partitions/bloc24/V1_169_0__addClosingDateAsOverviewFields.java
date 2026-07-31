package com.africinvest.migration.partitions.bloc24;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public class V1_169_0__addClosingDateAsOverviewFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<OverviewFields> closingDateOverviewFields = overviewFieldsRepository.findAllByMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_closingDate);
    if (closingDateOverviewFields.isEmpty()) {
      OverviewFields closingDate = new OverviewFields();
      closingDate.setLabel("Closing Date");
      closingDate.setLastModification(new Date());
      closingDate.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_closingDate);
      closingDate.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
      overviewFieldsRepository.save(closingDate);
    }
  }
}
