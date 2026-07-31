package com.africinvest.erp.domain.commons;

import com.africinvest.erp.enumerations.EmailSendingStrategyEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class EmailDependencies {

  @OneToOne(fetch = FetchType.LAZY)
  private EmailParams params;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EmailSendingStrategyEnum strategy;

  public EmailDependencies() {
  }

  public EmailDependencies(EmailParams params, EmailSendingStrategyEnum strategy) {
    this.params = params;
    this.strategy = strategy;
  }

}
