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
public class EconomicSectorsImportParameters {

  private final ParameterRepository parameterRepository;

  public Parameter getCategory(String value) {
    List<Parameter> economicSectorsCategory = parameterRepository.findParameterByValueAndTypeAndActiveTrue(value,
        ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY);
    if (economicSectorsCategory.size() == 1) {
      return economicSectorsCategory.get(0);
    } else if (economicSectorsCategory.size() == 0) {
      throw new ParameterNotFoundException("Economic Sectors Grant Parameter Category Not Found");
    } else {
      throw new DuplicatedParameterException("Economic Sectors Grant Parameter Category Duplicated");
    }
  }
}
