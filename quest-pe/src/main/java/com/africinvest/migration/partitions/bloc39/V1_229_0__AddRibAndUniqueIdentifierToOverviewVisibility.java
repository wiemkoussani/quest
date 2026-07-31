package com.africinvest.migration.partitions.bloc39;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_229_0__AddRibAndUniqueIdentifierToOverviewVisibility extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> overviewFieldsList = new ArrayList<>();
    int countCompanyIdField = overviewFieldsRepository.countOverviewFieldsByLabelAndMandatoryFieldsEnum("COMPANY ID", MandatoryFieldsEnum.AboutCompany_uniqueIdentifier);
    if (countCompanyIdField == 0) {
      OverviewFields overviewFields = new OverviewFields();
      overviewFields.setLabel("COMPANY ID");
      overviewFields.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
      overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
      overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_uniqueIdentifier);
      overviewFieldsList.add(overviewFields);
    }
    int countRIBField = overviewFieldsRepository.countOverviewFieldsByLabelAndMandatoryFieldsEnum("RIB", MandatoryFieldsEnum.AboutCompany_rib);
    if (countRIBField == 0) {
      OverviewFields overviewFields1 = new OverviewFields();
      overviewFields1.setLabel("RIB");
      overviewFields1.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
      overviewFields1.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
      overviewFields1.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_rib);
      overviewFieldsList.add(overviewFields1);
    }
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
  }
}
