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
public class EconomicPerformanceImportParameters {

  private final ParameterRepository parameterRepository;

  public Parameter getType(String value) {
    List<Parameter> economicPerformanceTypeParameter = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE);
    if (economicPerformanceTypeParameter.size() == 1) {
      return economicPerformanceTypeParameter.get(0);
    } else if (economicPerformanceTypeParameter.isEmpty()) {
      throw new ParameterNotFoundException("Economic Performance Grant Parameter Type Not Found");
    } else {
      throw new DuplicatedParameterException("Economic Performance Grant Parameter Type Duplicated");
    }
  }

  public Parameter getCategory(String value) {
    List<Parameter> economicPerformanceCategory = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY);
    if (economicPerformanceCategory.size() == 1) {
      return economicPerformanceCategory.get(0);
    } else if (economicPerformanceCategory.isEmpty()) {
      throw new ParameterNotFoundException("Economic Performance Grant Parameter Category Not Found");
    } else {
      throw new DuplicatedParameterException("Economic Performance Grant Parameter Category Duplicated");
    }
  }

  public Parameter getCompanyType(String value) {
    List<Parameter> economicPerformanceCategory = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE);
    if (economicPerformanceCategory.size() == 1) {
      return economicPerformanceCategory.get(0);
    } else if (economicPerformanceCategory.isEmpty()) {
      throw new ParameterNotFoundException("Economic Performance Grant Parameter Company Type Not Found");
    } else {
      throw new DuplicatedParameterException("Economic Performance Grant Parameter Company Type Duplicated");
    }
  }
}
