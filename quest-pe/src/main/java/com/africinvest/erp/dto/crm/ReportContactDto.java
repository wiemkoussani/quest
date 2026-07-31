package com.africinvest.erp.dto.crm;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportContactDto {

  private String fullName;
  private String emails;
  private String phoneNumbers;

  public ReportContactDto() {
  }
}
