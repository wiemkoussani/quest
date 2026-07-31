package com.africinvest.migration.partitions.bloc100;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_462_0__insertUserSubSidiaryParameters extends BaseJavaMigration {


  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);
  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  private final List<String> USER_SUBSIDIARY = List.of("cdginvest", "cdginvest-m", "cig");

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (client.equals("cdg")) {
      {
        List<Parameter> parametersTosave = new ArrayList<>();
        List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.USER_SUBSIDIARY);
        List<String> existingParameterValues = new ArrayList<>();
        for (Parameter existingParameter : existingParameters) {
          existingParameterValues.add(existingParameter.getValue());
        }
        int sortRank = 0;
        for (String userSubSidiary : USER_SUBSIDIARY) {
          if (!existingParameterValues.contains(userSubSidiary)) {
            sortRank++;
            Parameter parameter = new Parameter();
            parameter.setValue(userSubSidiary);
            parameter.setActive(true);
            parameter.setSortRank(sortRank);
            parameter.setType(ParameterTypeEnum.USER_SUBSIDIARY);
            parametersTosave.add(parameter);
          }
        }

        parameterRepository.saveAll(parametersTosave);
      }
    }

  }
}
