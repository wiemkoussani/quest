package com.africinvest.erp.domain.mailing;

import com.africinvest.erp.domain.quartzMail.MailReporter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import jakarta.persistence.*;

@Entity
@Data
@AllArgsConstructor
@ToString
public class MassMailInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long contactId;

  private Long mailJobId;

  private String emailAddress;

  @Column(columnDefinition = "boolean default false")
  private Boolean isSent;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(updatable = false)
  private MailJob mailJob;

  @OneToOne
  private MailReporter batchMailReporter;

  public MassMailInfo() {
    this.isSent = false;
  }

  public MailJob getMailJob() {
    return mailJob;
  }

  public void setMailJob(MailJob mailJob) {
    this.mailJob = mailJob;
  }
}
