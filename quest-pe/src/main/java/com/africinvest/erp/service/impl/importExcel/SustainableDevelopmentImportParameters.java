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
public class SustainableDevelopmentImportParameters {

  public final ParameterRepository parameterRepository;
  public final ImportCheckDataService importCheckDataService;

  public Parameter getCategory(String value) {
    List<Parameter> sustainableDevelopmentCategory = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY);
    if (sustainableDevelopmentCategory.size() == 1) {
      return sustainableDevelopmentCategory.get(0);
    } else if (sustainableDevelopmentCategory.isEmpty()) {
      throw new ParameterNotFoundException("Sustainable Development Grant Parameter Category Not Found");
    } else {
      throw new DuplicatedParameterException("Sustainable Development Grant Parameter Category Duplicated");
    }
  }
}
