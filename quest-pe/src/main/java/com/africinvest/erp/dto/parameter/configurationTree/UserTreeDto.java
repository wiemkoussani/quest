package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;

import com.africinvest.erp.dto.parameter.SubsidiaryParmeterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserTreeDto {

  private ArrayList<ParameterDto> userPositions;

  private ArrayList<SubsidiaryParmeterDto> userSubSidiaries;
}
