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
public class NationalInterestProjectImportParameters {

  private final ParameterRepository parameterRepository;

  public Parameter getCategory(String value) {
    List<Parameter> nationalInterestProjectCategoryParameter = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY);
    if (nationalInterestProjectCategoryParameter.size() == 1) {
      return nationalInterestProjectCategoryParameter.get(0);
    } else if (nationalInterestProjectCategoryParameter.isEmpty()) {
      throw new ParameterNotFoundException("National Interest Project Grant Parameter Category Not Found");
    } else {
      throw new DuplicatedParameterException("National Interest Project Grant Parameter Category Duplicated");
    }
  }
}
