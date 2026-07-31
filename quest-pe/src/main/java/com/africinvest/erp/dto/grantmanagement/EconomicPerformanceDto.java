package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.GrantSubCategoryEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EconomicPerformanceDto extends FtiGrantDto{
    private Double investmentAmount;
    private Double benefitPercentage;
    private Double premiumToBeVerified;
    private ParameterDto type;
    private ParameterDto category;
    private GrantSubCategoryEnum subCategory;
}
