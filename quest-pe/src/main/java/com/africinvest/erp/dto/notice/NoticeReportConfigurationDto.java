package com.africinvest.erp.dto.notice;

import com.africinvest.erp.domain.notice.ReportNoticeSignature;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeReportConfigurationDto {

  private Long id;

  private String opening;

  private String representation;

  private Set<ReportNoticeSignature> signatures;

  private Set<ReportNoticeContactDto> contacts;

  public NoticeReportConfigurationDto() {
    signatures = new HashSet<ReportNoticeSignature>();
    contacts = new HashSet<ReportNoticeContactDto>();
  }
}
