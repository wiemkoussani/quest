package com.africinvest.migration.partitions.bloc1_7;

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
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_23_0__AddAddressFieldsToOverviewVisibility extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> overviewFieldsList = new ArrayList<>();
    OverviewFields overviewFields = new OverviewFields();
    overviewFields.setLabel("City");
    overviewFields.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
    overviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
    overviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_city);
    overviewFieldsList.add(overviewFields);
    OverviewFields overviewFields1 = new OverviewFields();
    overviewFields1.setLabel("State");
    overviewFields1.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
    overviewFields1.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
    overviewFields1.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_state);
    overviewFieldsList.add(overviewFields1);
    OverviewFields overviewFields2 = new OverviewFields();
    overviewFields2.setLabel("Zip Code");
    overviewFields2.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
    overviewFields2.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
    overviewFields2.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_zipcode);
    overviewFieldsList.add(overviewFields2);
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
