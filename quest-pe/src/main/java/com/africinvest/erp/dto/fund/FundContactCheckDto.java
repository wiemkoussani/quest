package com.africinvest.erp.dto.fund;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FundContactCheckDto {

  private Long fundId;

  private Long investorId;

  private Long investorVehicleId;
}
