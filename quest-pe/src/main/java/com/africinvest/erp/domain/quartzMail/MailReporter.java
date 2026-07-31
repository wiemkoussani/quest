package com.africinvest.erp.domain.quartzMail;

import com.africinvest.erp.enumerations.QuartzStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MailReporter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private boolean isSent;
  private boolean isBounced;
  private boolean isOpened;

  @Column(columnDefinition = "int default 1")
  private int numberOfSent;

  @Enumerated(EnumType.STRING)
  private QuartzStatusEnum quartzStatus;

  private Integer executionCount;

  public MailReporter(boolean isSent, boolean isBounced, boolean isOpened) {
    this.isSent = isSent;
    this.isBounced = isBounced;
    this.isOpened = isOpened;
  }
}
