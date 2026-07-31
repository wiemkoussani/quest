package com.africinvest.migration.partitions.bloc65;

import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


public class V1_324_0__addOverviewFieldForCompanyCustomFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);

  private final CustomFieldRepository fieldRepository = SpringUtility.getBean(CustomFieldRepository.class);

  private final CustomFormRepository formRepository = SpringUtility.getBean(CustomFormRepository.class);

  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) {
    List<CustomField> fields = formRepository.findAllByEntityScopeIn(List.of(SubModuleScopeEnum.COMPANY_PROFILE))
        .stream().map(CustomForm::getFieldSets).flatMap(Collection::stream)
        .map(CustomFieldset::getFields).flatMap(Collection::stream).toList();
    List<OverviewFields> allOverviewFieldsList = new ArrayList<>();
    List<EnvironmentOverviewFields> allEnvironmentOverviewFieldsList = new ArrayList<>();
    List<OverviewFields> newOverviewFieldsList = new ArrayList<>();
    List<EnvironmentOverviewFields> newEnvironmentOverviewFieldsList = new ArrayList<>();
    for (CustomField field : fields) {
      OverviewFields overviewFields = field.getRelatedOverviewField();
      if (overviewFields == null) {
        overviewFields = new OverviewFields(field.getFieldName());
        overviewFields.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.CUSTOM_COMPANY_OVERVIEWS_FIELDSETS);
        overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.Custom_CompanyOverviews);
        field.setRelatedOverviewField(overviewFields);
        fieldRepository.save(field);
        newOverviewFieldsList.add(overviewFields);
      } else {
        overviewFields.setLabel(field.getFieldName());
      }
      allOverviewFieldsList.add(overviewFields);
    }
    overviewFieldsRepository.saveAll(allOverviewFieldsList);
    if (!newOverviewFieldsList.isEmpty()) {
      List<Status> statusList = (List<Status>) statusRepository.findAll();
      List<OverviewFieldsStatusConfiguration> newConfigs = new ArrayList<OverviewFieldsStatusConfiguration>();

      for (OverviewFields overviewItem : newOverviewFieldsList) {
        for (Status status : statusList) {
          newConfigs.add(new OverviewFieldsStatusConfiguration(status, overviewItem));
        }
      }
      overviewFieldsStatusConfigurationRepository.saveAll(newConfigs);
    }

  }
}