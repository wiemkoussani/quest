package com.africinvest.erp.dto.quartzMail;

import com.africinvest.erp.enumerations.QuartzStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchMailReporterDto {
  private Long id;
  private boolean isOpened;
  private boolean isSent;
  private boolean isBounced;
  private QuartzStatusEnum quartzStatus;
  private int numberOfSent;
}
