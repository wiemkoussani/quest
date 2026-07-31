package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeInvestorDto {

  private InvestorDto investor;

  private ShareholdingStats stats;

  public NoticeInvestorDto() {

  }
}
