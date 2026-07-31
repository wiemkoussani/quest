package com.africinvest.erp.dto.mailing;

import com.africinvest.erp.dto.quartzMail.BatchMailReporterDto;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MassMailInfoDto {

  private Long id;

  private Long contactId;

  private Long jobId;

  private String emailAddress;

  private Boolean isSent;

  private BatchMailReporterDto batchMailReporter;
}
