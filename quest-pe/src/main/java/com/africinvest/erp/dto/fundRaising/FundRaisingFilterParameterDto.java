package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingFilterParameterDto {

  private List<ParameterDto> fundRaisingStatus;

  private List<OrderedParameterDto> Temperature;

}
