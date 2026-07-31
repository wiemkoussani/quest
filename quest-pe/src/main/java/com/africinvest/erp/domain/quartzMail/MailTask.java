package com.africinvest.erp.domain.quartzMail;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MailTask {

  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Id
  private Long id;

  private String calledClass;
  private Date executionDate;

  @ManyToOne(fetch = FetchType.LAZY)
  private MailObject mailObject;

  @OneToOne
  private MailReporter mailReporter;

  public MailTask(
      String calledClass, Date executionDate, MailObject mailObject, MailReporter mailReporter) {
    this.calledClass = calledClass;
    this.executionDate = executionDate;
    this.mailObject = mailObject;
    this.mailReporter = mailReporter;
  }
}
