package com.africinvest.erp.dto.quartzMail;

import com.africinvest.erp.enumerations.QuartzStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MailReporterDto {
  private Long id;
  private boolean isOpened;
  private QuartzStatusEnum quartzStatus;
  private int numberOfSent;
}
