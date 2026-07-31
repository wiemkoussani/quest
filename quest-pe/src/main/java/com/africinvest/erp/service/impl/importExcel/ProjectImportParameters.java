package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectImportParameters {

  private final ParameterRepository parameterRepository;


  public Parameter getNatureOfInvestmentType(String value) {
    List<Parameter> natureOfInvestmentType = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT);
    if (natureOfInvestmentType.size() == 1) {
      return natureOfInvestmentType.get(0);
    } else if (natureOfInvestmentType.isEmpty()) {
      throw new ParameterNotFoundException("Nature Of Investment Parameter  Not Found");
    } else {
      throw new DuplicatedParameterException("Nature Of Investment Parameter Duplicated");
    }
  }

  public Parameter getSectorType(String value) {
    String newValue = value != null ? value.replace("_", " ") : null;
    List<Parameter> sectorType = parameterRepository.findParameterByValueAndTypeAndActiveTrue(newValue,
        ParameterTypeEnum.PROJECT_SECTOR);
    if (sectorType.size() == 1) {
      return sectorType.get(0);
    } else if (sectorType.isEmpty()) {
      throw new ParameterNotFoundException("Sector Parameter  Not Found");
    } else {
      throw new DuplicatedParameterException("Sector Parameter  Duplicated");
    }
  }

  public Parameter getActivityType(String value) {
    List<Parameter> activityType = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.PROJECT_ACTIVITY);
    if (activityType.size() == 1) {
      return activityType.get(0);
    } else if (activityType.isEmpty()) {
      throw new ParameterNotFoundException("Activity Parameter  Not Found");
    } else {
      throw new DuplicatedParameterException("Activity Parameter  Duplicated");
    }
  }
}
