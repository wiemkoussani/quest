package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeDto {

  private Long id;

  private FundNameDto fund;

  private String subject;

  private Date issueDate;

  private Date dueDate;

  private List<DrawdownDto> drawdownList;

  private String purpose;

  private List<InvestorDto> contributors;

  public NoticeDto() {
    this.drawdownList = new ArrayList<DrawdownDto>();
    this.contributors = new ArrayList<InvestorDto>();
  }
}
