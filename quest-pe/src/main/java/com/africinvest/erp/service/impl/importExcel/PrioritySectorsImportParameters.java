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
public class PrioritySectorsImportParameters {

  public final ParameterRepository parameterRepository;
  public final ImportCheckDataService importCheckDataService;

  public Parameter getCategory(String value) {
    List<Parameter> prioritySectorsCategory =
        parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
            ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY);
    if (prioritySectorsCategory.size() == 1) {
      return prioritySectorsCategory.get(0);
    } else if (prioritySectorsCategory.isEmpty()) {
      throw new ParameterNotFoundException("Priority Sectors Grant Parameter Category Not Found");
    } else {
      throw new DuplicatedParameterException("Priority Sectors Grant Parameter Category Duplicated");
    }
  }
}
