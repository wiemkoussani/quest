package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MeetingParametersDto {

  private List<ParameterDto> types;
}
