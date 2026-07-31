package com.africinvest.migration.partitions.bloc9_2;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_93_0__updateImpactThesisKPIsAndApprovedTransactionFieldset extends
    BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> fieldsToSave = new ArrayList<>();
    OverviewFields KPIs = overviewFieldsRepository.findByLabel("KPIs");
    KPIs.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);
    KPIs.setOverviewFieldType(OverviewFieldTypeEnum.PRIMARY);
    fieldsToSave.add(KPIs);

    OverviewFields approvedTransaction = overviewFieldsRepository.findByLabel(
        "Approved transaction");
    approvedTransaction.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);
    approvedTransaction.setOverviewFieldType(OverviewFieldTypeEnum.PRIMARY);
    fieldsToSave.add(approvedTransaction);

    OverviewFields impactThesis = overviewFieldsRepository.findByLabel("Impact Thesis");
    impactThesis.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.MAIN_TERMS);
    impactThesis.setOverviewFieldType(OverviewFieldTypeEnum.PRIMARY);
    fieldsToSave.add(impactThesis);

    overviewFieldsRepository.saveAll(fieldsToSave);
  }

}
