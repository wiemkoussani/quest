package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.crm.ReportContactDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeReportConfigDto {

  private Long id;
  private String representation;
  private List<ReportSignatureDto> signatures;
  private List<ReportContactDto> contacts;

  public NoticeReportConfigDto() {
    signatures = new ArrayList<ReportSignatureDto>();
    contacts = new ArrayList<ReportContactDto>();
  }
}
