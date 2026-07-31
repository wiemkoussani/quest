package com.africinvest.migration.partitions.bloc10_1;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_105_0__setAsOfDateVisibilityKeyAndCreateNewOverviewFieldforasofYear extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    OverviewFields asOfDate = overviewFieldsRepository.findByLabel("As of Date");
    asOfDate.setVisibilityKey("editDealCompanyOverview.asOfDate");
    overviewFieldsRepository.save(asOfDate);

    OverviewFields asOfYear = new OverviewFields();
    asOfYear.setLabel("Year");
    asOfYear.setLabelKey(asOfDate.getLabelKey());
    asOfYear.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_asOfYear);
    asOfYear.setRelatedFieldSetEnum(asOfDate.getRelatedFieldSetEnum());
    asOfYear.setRelatedEntityEnum(asOfDate.getRelatedEntityEnum());
    asOfYear.setOverviewFieldType(OverviewFieldTypeEnum.ALL);
    asOfYear.setVisibilityKey("editDealCompanyOverview.asOfYear");
    asOfYear.setLastModification(new Date());
    overviewFieldsRepository.save(asOfYear);
  }
}
