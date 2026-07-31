package com.africinvest.erp.dto.mailing;

import com.africinvest.erp.enumerations.MailJobStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MailJobDto {

  private Long id;

  private Long creationDate;

  private Long templateId;

  private String subject;

  private MailJobStatusEnum status;

  private Double progress;
}
