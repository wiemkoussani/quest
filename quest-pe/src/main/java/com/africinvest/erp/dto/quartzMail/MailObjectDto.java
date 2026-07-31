package com.africinvest.erp.dto.quartzMail;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MailObjectDto {
  private Long id;
  private String mailSubject;
  private String mailContent;
  private String mailTo;
}
