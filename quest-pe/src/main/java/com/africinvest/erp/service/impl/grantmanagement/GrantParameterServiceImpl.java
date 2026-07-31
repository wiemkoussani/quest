package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.grantmanagement.IGrantParameterService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GrantParameterServiceImpl implements IGrantParameterService {

  private final IParameterTypesService parameterTypeService;

  @Override
  public GrantParameterDto getGrantParameters() {
    GrantParameterDto grantParameterDto = new GrantParameterDto();
    grantParameterDto.setCategories(parameterTypeService.getCollectionByType(ParameterTypeEnum.GRANT_CATEGORY));
    grantParameterDto.setGrantBenefitNames(parameterTypeService.getCollectionByType(ParameterTypeEnum.GRANT_BENEFIT_NAME));
    grantParameterDto.setEconomicPerformanceGrantCategories(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY));
    grantParameterDto.setEconomicPerformanceGrantCompanyTypes(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE));
    grantParameterDto.setEconomicPerformanceGrantTypes(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE));
    grantParameterDto.setEconomicSectorsGrantCategories(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY));
    grantParameterDto.setNationalInterestProjectGrantCategories(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY));
    grantParameterDto.setPrioritySectorsGrantCategories(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY));
    grantParameterDto.setRegionalDevelopmentGrantTypes(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE));
    grantParameterDto.setSustainableDevelopmentGrantCategories(
        parameterTypeService.getCollectionByType(ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY));
    return grantParameterDto;
  }
}
