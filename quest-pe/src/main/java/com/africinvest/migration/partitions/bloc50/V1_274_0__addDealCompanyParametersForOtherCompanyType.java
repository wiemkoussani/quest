package com.africinvest.migration.partitions.bloc50;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class V1_274_0__addDealCompanyParametersForOtherCompanyType extends
    BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<String> parametersToBeSaved = Arrays.asList("Investment Fund", "Management Company", "Unspecified Type");
    List<Parameter> dealParametersToBeSaved = new ArrayList<>();
    List<Parameter> existingDealParameters = parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.OTHER_COMPANY_TYPE);
    Integer maxRank = getMaxRank(existingDealParameters);

    for (String parameterToBeSaved : parametersToBeSaved) {
      if (!isSavedParameter(parameterToBeSaved, existingDealParameters)) {
        maxRank++;
        Parameter dealParameter = new Parameter();
        dealParameter.setValue(parameterToBeSaved);
        dealParameter.setActive(true);
        dealParameter.setSortRank(maxRank);
        dealParameter.setType(ParameterTypeEnum.OTHER_COMPANY_TYPE);
        dealParametersToBeSaved.add(dealParameter);
      }
    }

    parameterRepository.saveAll(dealParametersToBeSaved);

  }

  private Integer getMaxRank(List<Parameter> existingDealParameters) {
    Integer maxRank = 0;
    for (Parameter parameter : existingDealParameters) {
      if (parameter.getSortRank() > maxRank) maxRank = parameter.getSortRank();
    }
    return maxRank;
  }

  private boolean isSavedParameter(String parameterToBeSaved, List<Parameter> existingDealParameters) {
    return existingDealParameters.stream().anyMatch(parameter -> parameter.getValue().equals(parameterToBeSaved));
  }
}
