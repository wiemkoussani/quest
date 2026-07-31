package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class GrantParameterDto {
    private List<ParameterDto> categories;
    private List<ParameterDto> regionalDevelopmentGrantTypes;
    private List<ParameterDto> economicPerformanceGrantTypes;
    private List<ParameterDto> economicPerformanceGrantCategories;
    private List<ParameterDto> economicPerformanceGrantCompanyTypes;
    private List<ParameterDto> prioritySectorsGrantCategories;
    private List<ParameterDto> economicSectorsGrantCategories;
    private List<ParameterDto> nationalInterestProjectGrantCategories;
    private List<ParameterDto> sustainableDevelopmentGrantCategories;
    private List<ParameterDto> grantBenefitNames;

}
