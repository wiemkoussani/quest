package com.africinvest.erp.dto.quartzMail;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MailHistoryDto {
  private Long id;
  private String calledClass;
  private Date executionDate;
  private MailReporterDto mailReporter;
  private MailObjectDto mailObject;
}
