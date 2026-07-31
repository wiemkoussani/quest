package com.africinvest.migration.partitions.bloc80;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_381_0__UpdateDealCurrencyAndAddCompanyCurrencyToOverviewVisibility extends BaseJavaMigration {

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);
  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);
  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    //Update OverviewFields
    List<OverviewFields> overviewFieldsList = new ArrayList<>();
    //Update Deal Currency (Currency)
    List<OverviewFields> dealCurrencyOverviewFields = overviewFieldsRepository.findByLabelAndMandatoryFieldsEnum("Currency",
        MandatoryFieldsEnum.AboutDeal_currency);
    OverviewFields dealCurrencyOverviewField =
        dealCurrencyOverviewFields.isEmpty() ? new OverviewFields() : dealCurrencyOverviewFields.get(0);
    dealCurrencyOverviewField.setLabel("Deal Currency");
    dealCurrencyOverviewField.setLabelKey("DEAL.CURRENCY");
    dealCurrencyOverviewField.setVisibilityKey("DEAL.CURRENCY");
    dealCurrencyOverviewField.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
    dealCurrencyOverviewField.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
    dealCurrencyOverviewField.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_currency);
    if (dealCurrencyOverviewFields.isEmpty()) {
      //Add new dealCurrencyOverviewField to List for new status addition
      overviewFieldsList.add(dealCurrencyOverviewField);
    } else {
      overviewFieldsRepository.save(dealCurrencyOverviewField);
    }

    //Add Company Currency
    OverviewFields companyCurrencyOverviewField = new OverviewFields();
    companyCurrencyOverviewField.setLabel("Company Currency");
    companyCurrencyOverviewField.setLabelKey("COMPANY.CURRENCY");
    dealCurrencyOverviewField.setVisibilityKey("COMPANY.CURRENCY");
    companyCurrencyOverviewField.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
    companyCurrencyOverviewField.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
    companyCurrencyOverviewField.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_companyCurrency);
    overviewFieldsList.add(companyCurrencyOverviewField);

    List<OverviewFields> savedOverviewFields = (List<OverviewFields>) overviewFieldsRepository.saveAll(
        overviewFieldsList);
    List<Status> statusList = (List<Status>) statusRepository.findAll();

    List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurationList = new ArrayList<>();
    savedOverviewFields.forEach(field -> {
      statusList.forEach(status -> {
        OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
        overviewFieldsStatusConfiguration.setDisplayed(true);
        overviewFieldsStatusConfiguration.setAssociatedField(field);
        overviewFieldsStatusConfiguration.setStatus(status);
        overviewFieldsStatusConfiguration.setMandatory(false);
        overviewFieldsStatusConfigurationList.add(overviewFieldsStatusConfiguration);
      });
    });
    overviewFieldsStatusConfigurationRepository.saveAll(overviewFieldsStatusConfigurationList);

    //Update EnvironmentOverviewFields
    List<EnvironmentOverviewFields> environmentOverviewFieldsList = new ArrayList<>();

    List<EnvironmentOverviewFields> dealCurrencyEnvironmentOverviewFields = environmentOverviewFieldsRepository.findByLabelAndMandatoryFieldsEnum(
        "Currency",
        MandatoryFieldsEnum.AboutDeal_currency);
    EnvironmentOverviewFields dealCurrencyEnvironmentOverviewField =
        dealCurrencyEnvironmentOverviewFields.isEmpty() ? new EnvironmentOverviewFields() : dealCurrencyEnvironmentOverviewFields.get(0);
    dealCurrencyEnvironmentOverviewField.setLabel("Deal Currency");
    dealCurrencyEnvironmentOverviewField.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_currency);
    if (dealCurrencyEnvironmentOverviewFields.isEmpty()) {
      //Add new dealCurrencyEnvironmentOverviewFields to List for new environment fields
      environmentOverviewFieldsList.add(dealCurrencyEnvironmentOverviewField);
    } else {
      environmentOverviewFieldsRepository.save(dealCurrencyEnvironmentOverviewField);
    }

    EnvironmentOverviewFields companyCurrencyEnvironmentOverviewFields = new EnvironmentOverviewFields("Company Currency",
        MandatoryFieldsEnum.AboutCompany_companyCurrency);
    environmentOverviewFieldsList.add(companyCurrencyEnvironmentOverviewFields);
    List<EnvironmentOverviewFields> savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.saveAll(
        environmentOverviewFieldsList);
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configs = new ArrayList<>();

    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();
    EnvironmentFields environmentFields_ERP = null;
    EnvironmentFields environmentFields_COMPANY = null;

    for (EnvironmentFields env : environmentFields) {
      if (env.getEnvironment().equals(QuestAppTypeEnum.ERP)) {
        environmentFields_ERP = env;
      } else if (env.getEnvironment().equals(QuestAppTypeEnum.COMPANY)) {
        environmentFields_COMPANY = env;
      }
    }

    for (EnvironmentOverviewFields overviewFields : savedEnvironmentOverviewFields) {
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_ERP);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_COMPANY);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);

    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(configs);
  }
}
