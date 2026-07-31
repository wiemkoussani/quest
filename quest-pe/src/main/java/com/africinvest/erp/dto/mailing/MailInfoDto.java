package com.africinvest.erp.dto.mailing;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MailInfoDto {

  private List<Long> receiversIds;

  private Long templateId;

  private String subject;

  private Long time;
}
