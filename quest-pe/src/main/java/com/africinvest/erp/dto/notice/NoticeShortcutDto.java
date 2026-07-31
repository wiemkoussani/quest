package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeShortcutDto {

  private Long id;

  private String subject;

  private Date issueDate;

  private Date dueDate;

  private String purpose;

  private FundNameDto fund;

  public NoticeShortcutDto() {

  }
}
