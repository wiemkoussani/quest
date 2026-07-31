package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class SustainableDevelopmentDto extends FtiGrantDto{
    private Double investmentAmount;
    private Double benefitPercentage;
    private Double premiumToBeVerified;
    private ParameterDto category;
}
