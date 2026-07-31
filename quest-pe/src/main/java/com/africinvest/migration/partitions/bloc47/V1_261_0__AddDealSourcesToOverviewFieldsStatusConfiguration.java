package com.africinvest.migration.partitions.bloc47;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_261_0__AddDealSourcesToOverviewFieldsStatusConfiguration extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);
  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> dealSourcesOverviewFieldsList = overviewFieldsRepository.findOverviewFieldsByLabelAndMandatoryFieldsEnum(
        "Deal Sources",
        MandatoryFieldsEnum.AboutDeal_dealSources);

    List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurationList = new ArrayList<>();
    List<Status> statusList = (List<Status>) statusRepository.findAll();

    dealSourcesOverviewFieldsList.forEach(field -> statusList.forEach(status -> {
      int count = overviewFieldsStatusConfigurationRepository.countByAssociatedFieldAndStatus(field, status);
      if (count == 0) {
        OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
        overviewFieldsStatusConfiguration.setDisplayed(true);
        overviewFieldsStatusConfiguration.setAssociatedField(field);
        overviewFieldsStatusConfiguration.setStatus(status);
        overviewFieldsStatusConfiguration.setMandatory(false);
        overviewFieldsStatusConfigurationList.add(overviewFieldsStatusConfiguration);
      }
    }));
    overviewFieldsStatusConfigurationRepository.saveAll(overviewFieldsStatusConfigurationList);
  }
}
