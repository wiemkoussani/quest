package com.africinvest.erp.dto.deal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HeldHistoryDto {

  private Long id;

  private Double held;

  private Long heldDate;

  private DealNameDto deal;

}
