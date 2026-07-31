package com.africinvest.migration.partitions.bloc8;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldSetRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_85_0__addStaticFieldsetToESGSnapshotCustomForm extends BaseJavaMigration {

  private final CustomFieldSetRepository fieldSetRepository = SpringUtility.getBean(
      CustomFieldSetRepository.class);
  private final CustomFormRepository formRepository = SpringUtility.getBean(
      CustomFormRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    final CustomFieldset ESGSnapshotFieldset = new CustomFieldset();
    ESGSnapshotFieldset.setStaticFieldset(true);
    ESGSnapshotFieldset.setHtmlId("ESG: ESGSnapshot");
    ESGSnapshotFieldset.setFieldsetName("ESG Snapshot");
    ESGSnapshotFieldset.setFieldsetOrder(0);

    final CustomFieldset devImpactFieldset = new CustomFieldset();
    devImpactFieldset.setStaticFieldset(true);
    devImpactFieldset.setHtmlId("ESG: devImpactFieldset");
    devImpactFieldset.setFieldsetName("Development Impact");
    devImpactFieldset.setFieldsetOrder(1);

    Optional<CustomForm> firstByEntityScope = formRepository.findFirstByEntityScope(
        SubModuleScopeEnum.ESG_SNAPSHOT);

    if (firstByEntityScope.isPresent()) {
      ESGSnapshotFieldset.setCustomForm(firstByEntityScope.get());
      devImpactFieldset.setCustomForm(firstByEntityScope.get());
    } else {
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setEntityScope(SubModuleScopeEnum.ESG_SNAPSHOT);
      newForm.setUpdatedAt(date);
      CustomForm savedForm = formRepository.save(newForm);
      ESGSnapshotFieldset.setCustomForm(savedForm);
      devImpactFieldset.setCustomForm(savedForm);
    }
    fieldSetRepository.save(ESGSnapshotFieldset);
    fieldSetRepository.save(devImpactFieldset);

  }

}
