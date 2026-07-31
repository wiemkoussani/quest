package com.africinvest.migration.partitions.bloc3;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_43_0__setMandatoryFieldsEnumforSomeOverviewFields extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> fieldsToSave = new ArrayList<>();
    OverviewFields revenue = overviewFieldsRepository.findByLabel("Revenue");
    revenue.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sales);
    fieldsToSave.add(revenue);

    OverviewFields netEquity = overviewFieldsRepository.findByLabel("Net Equity");
    netEquity.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_netEquity);
    fieldsToSave.add(netEquity);

    OverviewFields ebitda = overviewFieldsRepository.findByLabel("ebitda");
    ebitda.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_ebitda);
    fieldsToSave.add(ebitda);

    OverviewFields impactThesis = overviewFieldsRepository.findByLabel("Impact Thesis");
    impactThesis.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_impactThesis);
    fieldsToSave.add(impactThesis);

    overviewFieldsRepository.saveAll(fieldsToSave);
  }
}
