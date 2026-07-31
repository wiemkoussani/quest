package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NationalInterestProjectDto extends FtiGrantDto {
    private ParameterDto category;

    private String decreeReferences;
}
