package com.africinvest.migration.partitions.bloc44;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_251_0__addFundInChargeOverviewFieldToFti extends BaseJavaMigration {

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  private final StatusRepository statusRepository = SpringUtility.getBean(
      StatusRepository.class);

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class);

  private IQuestConfigService questConfigService = SpringUtility.getBean(
      IQuestConfigService.class);

  @Override
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES)) {
      addInvestmentEntityToOverviewFieldsIfNotExist();
    }
  }

  private void addInvestmentEntityToOverviewFieldsIfNotExist() {
    OverviewFields investmentEntity = new OverviewFields();
    int countInvestmentEntityField = overviewFieldsRepository.countOverviewFieldsByMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutDeal_investmentEntity);
    if (countInvestmentEntityField == 0) {
      investmentEntity.setLabel("Investment entity");
      investmentEntity.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
      investmentEntity.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
      investmentEntity.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_investmentEntity);

    }
    OverviewFields savedInvestmentEntity = overviewFieldsRepository.save(investmentEntity);
    List<Status> statusList = (List<Status>) statusRepository.findAll();

    List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurationList = new ArrayList<>();

    statusList.forEach(status -> {
      OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
      overviewFieldsStatusConfiguration.setDisplayed(true);
      overviewFieldsStatusConfiguration.setAssociatedField(savedInvestmentEntity);
      overviewFieldsStatusConfiguration.setStatus(status);
      overviewFieldsStatusConfiguration.setMandatory(false);
      overviewFieldsStatusConfigurationList.add(overviewFieldsStatusConfiguration);
    });
    overviewFieldsStatusConfigurationRepository.saveAll(overviewFieldsStatusConfigurationList);
  }

}
