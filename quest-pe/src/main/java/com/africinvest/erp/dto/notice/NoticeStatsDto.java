package com.africinvest.erp.dto.notice;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeStatsDto {

  private List<NoticeInvestorDto> investors;

  private List<DrawdownDto> drawdowns;

  private Long noticeId;

  private Long fundId;

  private Date issueDate;

  private boolean fromInput;

  public NoticeStatsDto() {
    this.investors = new ArrayList<NoticeInvestorDto>();
    this.drawdowns = new ArrayList<>();
  }
}
