package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegionalDevelopmentGrantImportParameters {

  private final ParameterRepository parameterRepository;


  public Parameter getType(String value) {
    List<Parameter> regionalDevelopmentGrantParameterType = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE);

    if (regionalDevelopmentGrantParameterType != null) {
      return regionalDevelopmentGrantParameterType.get(0);
    } else {
      throw new ParameterNotFoundException("Regional Development Grant Parameter Type Not Found");
    }
  }
}
