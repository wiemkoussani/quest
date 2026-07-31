package com.africinvest.erp.dto.notice;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeValidationDto {

  private Long noticeId;

  private Long fundId;

  private Date dueDate;

  public NoticeValidationDto() {

  }

  public NoticeValidationDto(Long fundId, Date dueDate) {
    this.fundId = fundId;
    this.dueDate = dueDate;
  }
}
