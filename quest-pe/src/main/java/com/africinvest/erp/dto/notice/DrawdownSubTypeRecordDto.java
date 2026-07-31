package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownSubTypeRecordDto {

  private Long id;

  private DrawdownSubTypeDto drawdownSubType;

  private InvestorDto investor;

  private boolean checked;

  private boolean recallable;

  private Double amount;

  private ShareholdingStats stats;

  private Double amountPercentage;

  private Long cashflowId;

}
