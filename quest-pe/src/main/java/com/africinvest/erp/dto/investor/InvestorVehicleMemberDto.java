package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.service.chat.IMember;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorVehicleMemberDto extends InvestorVehicleDto implements IMember {
  private DocumentDto image;
}
