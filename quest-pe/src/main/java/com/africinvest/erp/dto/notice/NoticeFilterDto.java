package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeFilterDto {

  private List<FundNameDto> funds;

  private Date fromDate;

  private Date toDate;

  private List<DrawdownDto> drawdowns;

  public NoticeFilterDto() {
    this.funds = new ArrayList<FundNameDto>();
    this.drawdowns = new ArrayList<DrawdownDto>();
  }
}
