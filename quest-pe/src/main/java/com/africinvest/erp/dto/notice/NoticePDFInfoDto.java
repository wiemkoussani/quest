package com.africinvest.erp.dto.notice;

import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticePDFInfoDto {

  private Long investorId;

  private NoticeSubTypeEnum type;

  private Date issueDate;

  private Double totalCommitments;

  private Long noticeId;

  private Long fundId;

  private boolean isGlobal;

  public NoticePDFInfoDto() {

  }

  public NoticePDFInfoDto(Long noticeId, Date issueDate, boolean isGlobal) {
    this.noticeId = noticeId;
    this.issueDate = issueDate;
    this.isGlobal = isGlobal;
  }
}
