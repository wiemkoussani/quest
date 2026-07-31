package com.africinvest.erp.domain.notice;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ReportNoticeSignature {

  @Column
  private String fullName;

  @Column
  private String position;
}
