package com.africinvest.migration.partitions.bloc40;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_230_0__UpdatePromoterLabelParameter extends BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  private IQuestConfigService questConfigService = SpringUtility.getBean(
      IQuestConfigService.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES)) {
      List<Parameter> promoterParameter = parameterRepository.findParameterByValueAndType("Promoter", ParameterTypeEnum.CONTACT_JOB);
      if (promoterParameter.size() == 1) {
        promoterParameter.get(0).setValue("Promoteur");
      }
    }
  }
}
