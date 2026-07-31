package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingSimpleParameterDto {

  private Long id;

  private AfricinvestEntityDto shareholderDetails;

  private Double amount;

}
