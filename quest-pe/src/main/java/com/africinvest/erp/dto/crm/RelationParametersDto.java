package com.africinvest.erp.dto.crm;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RelationParametersDto {

  private List<ParameterDto> relationTypesList = new ArrayList<ParameterDto>();
}
